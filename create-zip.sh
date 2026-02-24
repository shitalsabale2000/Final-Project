#!/bin/bash

# E-AgriTrade Project - ZIP Creation Script for Sharing
# This script creates a clean ZIP file excluding large build folders

echo "======================================"
echo "E-AgriTrade Project ZIP Creator"
echo "======================================"
echo ""

# Set the project directory (parent of this script)
PROJECT_DIR="/Users/suraj.dilipjadhav/repos/dotnet-project"
OUTPUT_DIR="/Users/suraj.dilipjadhav/Desktop"
ZIP_NAME="eagritrade-project-$(date +%Y%m%d).zip"
OUTPUT_PATH="$OUTPUT_DIR/$ZIP_NAME"

echo "Project directory: $PROJECT_DIR"
echo "Output location: $OUTPUT_PATH"
echo ""

# Change to the parent directory
cd "$PROJECT_DIR/.." || exit 1

echo "Creating ZIP file..."
echo "This may take a few minutes..."
echo ""

# Create ZIP excluding large folders
zip -r "$OUTPUT_PATH" "dotnet-project" \
  -x "*/node_modules/*" \
  -x "*/target/*" \
  -x "*/bin/*" \
  -x "*/obj/*" \
  -x "*/.vs/*" \
  -x "*/.mvn/*" \
  -x "*/.idea/*" \
  -x "*.db" \
  -x "*.db-shm" \
  -x "*.db-wal" \
  -x "*.log" \
  -x "*/.git/*" \
  -x "*.swp" \
  -x "*.swo" \
  -x "*/.DS_Store" \
  -x "*/package-lock.json" \
  -x "*/mvnw" \
  -x "*/mvnw.cmd" \
  -q

if [ $? -eq 0 ]; then
    echo "✅ SUCCESS!"
    echo ""
    echo "ZIP file created at:"
    echo "  $OUTPUT_PATH"
    echo ""
    
    # Get file size
    SIZE=$(du -h "$OUTPUT_PATH" | cut -f1)
    echo "File size: $SIZE"
    echo ""
    echo "======================================"
    echo "Next steps:"
    echo "1. Find the ZIP file on your Desktop"
    echo "2. Share it with your friend via:"
    echo "   - USB drive"
    echo "   - Google Drive / OneDrive"
    echo "   - WeTransfer"
    echo "   - Email (if small enough)"
    echo ""
    echo "3. Send SETUP-WINDOWS.md to your friend"
    echo "   (it's included in the ZIP)"
    echo "======================================"
else
    echo "❌ ERROR: Failed to create ZIP file"
    exit 1
fi
