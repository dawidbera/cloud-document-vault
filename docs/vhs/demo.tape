# Reproducible VHS demo for Cloud-Native Document Vault
Output docs/assets/demo.gif

Require curl
Require aws

Set Shell "bash"
Set FontSize 14
Set Width 1100
Set Height 680
Set Padding 20
Set Theme "Catppuccin Mocha"
Set TypingSpeed 35ms

Type "# 1. Check backend health (credentials resolved from Secrets Manager)"
Enter
Type "curl -s http://127.0.0.1:8081/actuator/health"
Enter
Sleep 1.5s

Type "# 2. Upload a document via POST /api/documents"
Enter
Type "echo 'Cloud-Native Document Vault Demo' > /tmp/vhs-demo.txt"
Enter
Type "UPLOAD=$(curl -s -F 'file=@/tmp/vhs-demo.txt;type=text/plain' http://127.0.0.1:8081/api/documents)"
Enter
Type "echo $UPLOAD | python3 -m json.tool"
Enter
Sleep 2s

Type "# 3. List stored documents in PostgreSQL"
Enter
Type "curl -s http://127.0.0.1:8081/api/documents | python3 -m json.tool | head -n 14"
Enter
Sleep 2s

Type "# 4. Request presigned S3 URL and download object"
Enter
Type `DOC_ID=$(python3 -c 'import json,sys; print(json.loads(sys.argv[1])["id"])' "$UPLOAD")`
Enter
Type `DL_URL=$(curl -s http://127.0.0.1:8081/api/documents/$DOC_ID/download | python3 -c 'import json,sys; print(json.load(sys.stdin)["downloadUrl"])')`
Enter
Type `curl -4 -s "$DL_URL"`
Enter
Sleep 2s

Type "# 5. Verify S3 buckets and run DR backup"
Enter
Type "AWS_ACCESS_KEY_ID=test AWS_SECRET_ACCESS_KEY=test AWS_DEFAULT_REGION=us-east-1 aws --endpoint-url=${AWS_ENDPOINT_URL:-http://localhost:4566} s3 ls s3://doc-vault-documents/documents/"
Enter
Sleep 1.5s
Type "./scripts/backup-s3.sh"
Enter
Sleep 2.5s
