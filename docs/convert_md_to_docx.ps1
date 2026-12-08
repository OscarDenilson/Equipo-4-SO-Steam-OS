param(
    [string]$MdPath = "c:\Users\oscar\OneDrive\Escritorio\Sistemas Operativo Steam OS\REPORTE_BASE_DE_DATOS.md",
    [string]$DocxPath = "c:\Users\oscar\OneDrive\Escritorio\Sistemas Operativo Steam OS\REPORTE_BASE_DE_DATOS.docx"
)

Add-Type -AssemblyName System.IO.Compression.FileSystem

$tempDir = Join-Path $env:TEMP ("docx_" + [System.Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $tempDir -Force | Out-Null

$wordDir = Join-Path $tempDir "word"
$relsDir = Join-Path $tempDir "_rels"
$wordRelsDir = Join-Path $wordDir "_rels"
$docPropsDir = Join-Path $tempDir "docProps"

New-Item -ItemType Directory -Path $wordDir -Force | Out-Null
New-Item -ItemType Directory -Path $relsDir -Force | Out-Null
New-Item -ItemType Directory -Path $wordRelsDir -Force | Out-Null
New-Item -ItemType Directory -Path $docPropsDir -Force | Out-Null

$utf8 = New-Object System.Text.UTF8Encoding($false)

# 1. [Content_Types].xml
$contentTypes = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n" +
'<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">' + "`n" +
'  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>' + "`n" +
'  <Default Extension="xml" ContentType="application/xml"/>' + "`n" +
'  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>' + "`n" +
'  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>' + "`n" +
'  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>' + "`n" +
'  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>' + "`n" +
'</Types>'
[System.IO.File]::WriteAllText((Join-Path $tempDir "[Content_Types].xml"), $contentTypes, $utf8)

# 2. _rels/.rels
$rootRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n" +
'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' + "`n" +
'  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>' + "`n" +
'  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>' + "`n" +
'  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>' + "`n" +
'</Relationships>'
[System.IO.File]::WriteAllText((Join-Path $relsDir ".rels"), $rootRels, $utf8)

# 3. docProps/core.xml
$coreProps = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n" +
'<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties" xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:dcterms="http://purl.org/dc/terms/" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">' + "`n" +
'  <dc:title>Reporte Tecnico de Arquitectura y Funcionamiento de la Base de Datos</dc:title>' + "`n" +
'  <dc:subject>Sistemas Operativos - SOSteam OS</dc:subject>' + "`n" +
'  <dc:creator>Equipo 4</dc:creator>' + "`n" +
'  <cp:lastModifiedBy>Equipo 4</cp:lastModifiedBy>' + "`n" +
'</cp:coreProperties>'
[System.IO.File]::WriteAllText((Join-Path $docPropsDir "core.xml"), $coreProps, $utf8)

# 4. docProps/app.xml
$appProps = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n" +
'<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties">' + "`n" +
'  <Application>Microsoft Office Word</Application>' + "`n" +
'  <Company>FIME UANL</Company>' + "`n" +
'</Properties>'
[System.IO.File]::WriteAllText((Join-Path $docPropsDir "app.xml"), $appProps, $utf8)

# 5. word/_rels/document.xml.rels
$docRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n" +
'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' + "`n" +
'  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>' + "`n" +
'</Relationships>'
[System.IO.File]::WriteAllText((Join-Path $wordRelsDir "document.xml.rels"), $docRels, $utf8)

# 6. word/styles.xml
$styles = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n" +
'<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">' + "`n" +
'  <w:docDefaults>' + "`n" +
'    <w:rPrDefault>' + "`n" +
'      <w:rPr>' + "`n" +
'        <w:rFonts w:ascii="Calibri" w:hAnsi="Calibri" w:cs="Calibri"/>' + "`n" +
'        <w:sz w:val="22"/>' + "`n" +
'        <w:szCs w:val="22"/>' + "`n" +
'        <w:color w:val="2B2D42"/>' + "`n" +
'      </w:rPr>' + "`n" +
'    </w:rPrDefault>' + "`n" +
'    <w:pPrDefault>' + "`n" +
'      <w:pPr>' + "`n" +
'        <w:spacing w:line="276" w:lineRule="auto" w:after="120"/>' + "`n" +
'      </w:pPr>' + "`n" +
'    </w:pPrDefault>' + "`n" +
'  </w:docDefaults>' + "`n" +
'  <w:style w:type="paragraph" w:default="1" w:styleId="Normal">' + "`n" +
'    <w:name w:val="Normal"/>' + "`n" +
'  </w:style>' + "`n" +
'  <w:style w:type="paragraph" w:styleId="Heading1">' + "`n" +
'    <w:name w:val="heading 1"/>' + "`n" +
'    <w:pPr>' + "`n" +
'      <w:spacing w:before="360" w:after="140"/>' + "`n" +
'    </w:pPr>' + "`n" +
'    <w:rPr>' + "`n" +
'      <w:rFonts w:ascii="Calibri" w:hAnsi="Calibri"/>' + "`n" +
'      <w:b/>' + "`n" +
'      <w:color w:val="0D3B66"/>' + "`n" +
'      <w:sz w:val="32"/>' + "`n" +
'    </w:rPr>' + "`n" +
'  </w:style>' + "`n" +
'  <w:style w:type="paragraph" w:styleId="Heading2">' + "`n" +
'    <w:name w:val="heading 2"/>' + "`n" +
'    <w:pPr>' + "`n" +
'      <w:spacing w:before="240" w:after="100"/>' + "`n" +
'    </w:pPr>' + "`n" +
'    <w:rPr>' + "`n" +
'      <w:rFonts w:ascii="Calibri" w:hAnsi="Calibri"/>' + "`n" +
'      <w:b/>' + "`n" +
'      <w:color w:val="1E555C"/>' + "`n" +
'      <w:sz w:val="26"/>' + "`n" +
'    </w:rPr>' + "`n" +
'  </w:style>' + "`n" +
'  <w:style w:type="paragraph" w:styleId="Heading3">' + "`n" +
'    <w:name w:val="heading 3"/>' + "`n" +
'    <w:pPr>' + "`n" +
'      <w:spacing w:before="180" w:after="60"/>' + "`n" +
'    </w:pPr>' + "`n" +
'    <w:rPr>' + "`n" +
'      <w:rFonts w:ascii="Calibri" w:hAnsi="Calibri"/>' + "`n" +
'      <w:b/>' + "`n" +
'      <w:color w:val="2B6CB0"/>' + "`n" +
'      <w:sz w:val="23"/>' + "`n" +
'    </w:rPr>' + "`n" +
'  </w:style>' + "`n" +
'</w:styles>'
[System.IO.File]::WriteAllText((Join-Path $wordDir "styles.xml"), $styles, $utf8)

# 7. Helper functions
function Escape-XmlText([string]$text) {
    if ([string]::IsNullOrEmpty($text)) { return "" }
    return [System.Security.SecurityElement]::Escape($text)
}

function Format-Runs([string]$text) {
    $xml = ""
    $pattern = '(\*\*.*?\*\*|`.*?`)'
    $parts = [regex]::Split($text, $pattern)
    foreach ($part in $parts) {
        if ([string]::IsNullOrEmpty($part)) { continue }
        if ($part.StartsWith('**') -and $part.EndsWith('**') -and $part.Length -ge 4) {
            $inner = $part.Substring(2, $part.Length - 4)
            $esc = Escape-XmlText $inner
            $xml += '<w:r><w:rPr><w:b/><w:color w:val="0D3B66"/></w:rPr><w:t xml:space="preserve">' + $esc + '</w:t></w:r>'
        } elseif ($part.StartsWith('`') -and $part.EndsWith('`') -and $part.Length -ge 2) {
            $inner = $part.Substring(1, $part.Length - 2)
            $esc = Escape-XmlText $inner
            $xml += '<w:r><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas"/><w:color w:val="C026D3"/><w:sz w:val="20"/></w:rPr><w:t xml:space="preserve">' + $esc + '</w:t></w:r>'
        } else {
            $esc = Escape-XmlText $part
            $xml += '<w:r><w:t xml:space="preserve">' + $esc + '</w:t></w:r>'
        }
    }
    return $xml
}

$mdLines = [System.IO.File]::ReadAllLines($MdPath, [System.Text.Encoding]::UTF8)

$bodyXml = New-Object System.Text.StringBuilder
[void]$bodyXml.Append('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + "`n")
[void]$bodyXml.Append('<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">' + "`n")
[void]$bodyXml.Append('<w:body>' + "`n")

$inCodeBlock = $false
$codeLines = New-Object System.Collections.Generic.List[string]

$inTable = $false
$tableRows = New-Object System.Collections.Generic.List[string]

function Flush-Table {
    if ($tableRows.Count -eq 0) { return }
    [void]$bodyXml.Append('<w:tbl><w:tblPr><w:tblW w:w="5000" w:type="pct"/><w:tblBorders><w:top w:val="single" w:sz="8" w:space="0" w:color="CBD5E1"/><w:bottom w:val="single" w:sz="8" w:space="0" w:color="CBD5E1"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/><w:insideV w:val="none"/><w:left w:val="none"/><w:right w:val="none"/></w:tblBorders><w:tblCellMar><w:top w:w="120" w:type="dxa"/><w:left w:w="160" w:type="dxa"/><w:bottom w:w="120" w:type="dxa"/><w:right w:w="160" w:type="dxa"/></w:tblCellMar></w:tblPr>')
    $isHeader = $true
    $rowIdx = 0
    foreach ($rLine in $tableRows) {
        if ($rLine -match '^\|?\s*[-:]+\s*\|') {
            continue
        }
        $cells = $rLine.Trim().Trim('|').Split('|')
        if ($isHeader) {
            [void]$bodyXml.Append('<w:tr><w:trPr><w:tblHeader/></w:trPr>')
            foreach ($c in $cells) {
                $cText = $c.Trim()
                $cEsc = Escape-XmlText $cText
                [void]$bodyXml.Append('<w:tc><w:tcPr><w:shd w:val="clear" w:color="auto" w:fill="0D3B66"/></w:tcPr><w:p><w:pPr><w:spacing w:before="60" w:after="60"/></w:pPr><w:r><w:rPr><w:b/><w:color w:val="FFFFFF"/><w:sz w:val="21"/></w:rPr><w:t>' + $cEsc + '</w:t></w:r></w:p></w:tc>')
            }
            [void]$bodyXml.Append('</w:tr>')
            $isHeader = $false
        } else {
            $bg = if ($rowIdx % 2 -eq 1) { 'F8FAFC' } else { 'FFFFFF' }
            [void]$bodyXml.Append('<w:tr>')
            foreach ($c in $cells) {
                $cText = $c.Trim()
                $cFormatted = Format-Runs $cText
                [void]$bodyXml.Append('<w:tc><w:tcPr><w:shd w:val="clear" w:color="auto" w:fill="' + $bg + '"/></w:tcPr><w:p><w:pPr><w:spacing w:before="40" w:after="40"/></w:pPr>' + $cFormatted + '</w:p></w:tc>')
            }
            [void]$bodyXml.Append('</w:tr>')
            $rowIdx++
        }
    }
    [void]$bodyXml.Append('</w:tbl>')
    [void]$bodyXml.Append('<w:p><w:pPr><w:spacing w:before="0" w:after="140"/></w:pPr></w:p>')
    $tableRows.Clear()
}

function Flush-CodeBlock {
    if ($codeLines.Count -eq 0) { return }
    foreach ($cLine in $codeLines) {
        $esc = Escape-XmlText $cLine
        [void]$bodyXml.Append('<w:p><w:pPr><w:shd w:val="clear" w:color="auto" w:fill="F1F5F9"/><w:ind w:left="360" w:right="360"/><w:spacing w:line="240" w:lineRule="auto" w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas"/><w:sz w:val="19"/><w:color w:val="1E293B"/></w:rPr><w:t xml:space="preserve">' + $esc + '</w:t></w:r></w:p>')
    }
    [void]$bodyXml.Append('<w:p><w:pPr><w:spacing w:before="0" w:after="140"/></w:pPr></w:p>')
    $codeLines.Clear()
}

$lineIdx = 0
while ($lineIdx -lt $mdLines.Length) {
    $rawLine = $mdLines[$lineIdx]
    $trimmed = $rawLine.Trim()

    # Manejo de bloques de código
    if ($trimmed.StartsWith('```')) {
        if ($inCodeBlock) {
            $inCodeBlock = $false
            Flush-CodeBlock
        } else {
            if ($inTable) { $inTable = $false; Flush-Table }
            $inCodeBlock = $true
        }
        $lineIdx++
        continue
    }

    if ($inCodeBlock) {
        $codeLines.Add($rawLine)
        $lineIdx++
        continue
    }

    # Manejo de tablas
    if ($trimmed.StartsWith('|') -and $trimmed.EndsWith('|')) {
        $inTable = $true
        $tableRows.Add($trimmed)
        $lineIdx++
        continue
    } else {
        if ($inTable) {
            $inTable = $false
            Flush-Table
        }
    }

    # Separadores horizontales
    if ($trimmed -eq '---' -or $trimmed -eq '***') {
        [void]$bodyXml.Append('<w:p><w:pPr><w:pBdr><w:bottom w:val="single" w:sz="8" w:space="8" w:color="CBD5E1"/></w:pBdr><w:spacing w:before="120" w:after="160"/></w:pPr></w:p>')
        $lineIdx++
        continue
    }

    # Encabezados
    if ($trimmed.StartsWith('# ')) {
        $titleText = $trimmed.Substring(2).Trim()
        $esc = Escape-XmlText $titleText
        [void]$bodyXml.Append('<w:p><w:pPr><w:spacing w:before="240" w:after="120"/><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:b/><w:color w:val="0D3B66"/><w:sz w:val="38"/></w:rPr><w:t>' + $esc + '</w:t></w:r></w:p>')
        $lineIdx++
        continue
    }

    if ($trimmed.StartsWith('## ')) {
        $h1Text = $trimmed.Substring(3).Trim()
        $esc = Escape-XmlText $h1Text
        [void]$bodyXml.Append('<w:p><w:pPr><w:pStyle w:val="Heading1"/><w:pBdr><w:bottom w:val="single" w:sz="12" w:space="4" w:color="0D3B66"/></w:pBdr></w:pPr><w:r><w:t>' + $esc + '</w:t></w:r></w:p>')
        $lineIdx++
        continue
    }

    if ($trimmed.StartsWith('### ')) {
        $h2Text = $trimmed.Substring(4).Trim()
        $esc = Escape-XmlText $h2Text
        [void]$bodyXml.Append('<w:p><w:pPr><w:pStyle w:val="Heading2"/></w:pPr><w:r><w:t>' + $esc + '</w:t></w:r></w:p>')
        $lineIdx++
        continue
    }

    if ($trimmed.StartsWith('#### ')) {
        $h3Text = $trimmed.Substring(5).Trim()
        $esc = Escape-XmlText $h3Text
        [void]$bodyXml.Append('<w:p><w:pPr><w:pStyle w:val="Heading3"/></w:pPr><w:r><w:t>' + $esc + '</w:t></w:r></w:p>')
        $lineIdx++
        continue
    }

    # Bullets anidados
    if ($rawLine.StartsWith('  * ') -or $rawLine.StartsWith('  - ')) {
        $bulletContent = $rawLine.TrimStart().Substring(2).Trim()
        $runs = Format-Runs $bulletContent
        [void]$bodyXml.Append('<w:p><w:pPr><w:ind w:left="720" w:hanging="240"/><w:spacing w:before="30" w:after="40"/></w:pPr><w:r><w:rPr><w:color w:val="2B6CB0"/></w:rPr><w:t xml:space="preserve">- </w:t></w:r>' + $runs + '</w:p>')
        $lineIdx++
        continue
    }

    if ($trimmed.StartsWith('* ') -or $trimmed.StartsWith('- ')) {
        $bulletContent = $trimmed.Substring(2).Trim()
        $runs = Format-Runs $bulletContent
        [void]$bodyXml.Append('<w:p><w:pPr><w:ind w:left="360" w:hanging="240"/><w:spacing w:before="40" w:after="60"/></w:pPr><w:r><w:rPr><w:b/><w:color w:val="0D3B66"/></w:rPr><w:t xml:space="preserve">• </w:t></w:r>' + $runs + '</w:p>')
        $lineIdx++
        continue
    }

    # Bloques de nota / cita
    if ($trimmed.StartsWith('> ')) {
        $quoteText = $trimmed.Substring(2).Trim()
        $runs = Format-Runs $quoteText
        [void]$bodyXml.Append('<w:p><w:pPr><w:pBdr><w:left w:val="single" w:sz="36" w:space="15" w:color="1E555C"/></w:pBdr><w:shd w:val="clear" w:color="auto" w:fill="F0F7F7"/><w:ind w:left="360" w:right="240"/><w:spacing w:before="80" w:after="80"/></w:pPr>' + $runs + '</w:p>')
        $lineIdx++
        continue
    }

    # Párrafo normal
    if (-not [string]::IsNullOrWhiteSpace($trimmed)) {
        if ($lineIdx -le 6 -and $trimmed.StartsWith('**') -and $trimmed.EndsWith('**')) {
            $runs = Format-Runs $trimmed
            [void]$bodyXml.Append('<w:p><w:pPr><w:spacing w:before="40" w:after="40"/><w:jc w:val="center"/></w:pPr>' + $runs + '</w:p>')
        } else {
            $runs = Format-Runs $trimmed
            [void]$bodyXml.Append('<w:p><w:pPr><w:spacing w:before="0" w:after="100"/></w:pPr>' + $runs + '</w:p>')
        }
    }

    $lineIdx++
}

if ($inTable) { Flush-Table }
if ($inCodeBlock) { Flush-CodeBlock }

[void]$bodyXml.Append('</w:body></w:document>')

[System.IO.File]::WriteAllText((Join-Path $wordDir "document.xml"), $bodyXml.ToString(), $utf8)

# 8. Empaquetar a .docx
if (Test-Path $DocxPath) {
    Remove-Item -Path $DocxPath -Force
}

[System.IO.Compression.ZipFile]::CreateFromDirectory($tempDir, $DocxPath)
Remove-Item -Path $tempDir -Recurse -Force

$resFile = Get-Item $DocxPath
Write-Output "DOCUMENTO_WORD_CREADO: $($resFile.FullName) | TAMANO: $($resFile.Length) bytes"
