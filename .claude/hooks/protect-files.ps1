$inputJson = [Console]::In.ReadToEnd() | ConvertFrom-Json

$filePath = $inputJson.tool_input.file_path

if ($filePath -match '(^|[\\/])(application\.properties|\.env|pom\.xml)$') {
    [Console]::Error.WriteLine(
        "Protected file modification blocked: $filePath"
    )
    exit 2
}

exit 0