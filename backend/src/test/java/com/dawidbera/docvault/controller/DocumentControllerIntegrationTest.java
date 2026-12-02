package com.dawidbera.docvault.controller;

import com.dawidbera.docvault.service.DocumentStorageService;
import com.dawidbera.docvault.service.UploadMetricsPublisher;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DocumentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DocumentStorageService storageService;

    @MockBean
    private UploadMetricsPublisher uploadMetricsPublisher;

    @Test
    void uploadListAndDownloadFlowWorksEndToEnd() throws Exception {
        when(storageService.upload(anyString(), anyString(), anyLong(), any()))
                .thenReturn("documents/sample-contract.txt");
        when(storageService.generatePresignedDownloadUrl("documents/sample-contract.txt", "contract.txt"))
                .thenReturn("http://localhost:4566/doc-vault-documents/documents/sample-contract.txt?X-Amz-Signature=123");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "contract.txt",
                "text/plain",
                "confidential".getBytes(StandardCharsets.UTF_8)
        );

        MvcResult uploadResult = mockMvc.perform(multipart("/api/documents").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("contract.txt"))
                .andExpect(jsonPath("$.s3Key").value("documents/sample-contract.txt"))
                .andReturn();

        JsonNode created = objectMapper.readTree(uploadResult.getResponse().getContentAsString());
        String id = created.get("id").asText();
        assertThat(id).isNotBlank();
        verify(uploadMetricsPublisher).recordUpload();

        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].name").value("contract.txt"));

        mockMvc.perform(get("/api/documents/{id}/download", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentId").value(id))
                .andExpect(jsonPath("$.downloadUrl").value(
                        "http://localhost:4566/doc-vault-documents/documents/sample-contract.txt?X-Amz-Signature=123"
                ));
    }

    @Test
    void emptyFileReturnsBadRequest() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

        mockMvc.perform(multipart("/api/documents").file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void unknownDocumentIdReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/documents/{id}/download", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
