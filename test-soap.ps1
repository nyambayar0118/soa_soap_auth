# -------------------------------
# SOAP Test Script for Windows
# -------------------------------

# URL of your SOAP service
$Url = "http://localhost:8080/ws"

# Basic Auth credentials
$Username = "admin"
$Password = "admin123"
$Base64AuthInfo = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${Username}:${Password}"))

# Common headers for SOAP requests
$Headers = @{
    "Content-Type" = "text/xml;charset=UTF-8"
    "Authorization" = "Basic $Base64AuthInfo"
}

# -------------------------------
# Register User Request
# -------------------------------
$RegisterPayload = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:auth="http://auth.soap.icsi437.mn">
   <soapenv:Header/>
   <soapenv:Body>
      <auth:RegisterUserRequest>
         <username>nyamba</username>
         <email>nyamba@example.com</email>
         <password>mypassword</password>
      </auth:RegisterUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

Write-Host "===== Register User ====="
try {
    $RegisterResponse = Invoke-RestMethod -Uri $Url -Method Post -Body $RegisterPayload -Headers $Headers
    Write-Host $RegisterResponse.OuterXml
} catch {
    Write-Error "Register User failed: $_"
}

# -------------------------------
# Login User Request
# -------------------------------
$LoginPayload = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:auth="http://auth.soap.icsi437.mn">
   <soapenv:Header/>
   <soapenv:Body>
      <auth:LoginUserRequest>
         <username>nyamba</username>
         <password>mypassword1</password>
      </auth:LoginUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

Write-Host "===== Login User ====="
try {
    $LoginResponse = Invoke-RestMethod -Uri $Url -Method Post -Body $LoginPayload -Headers $Headers
    Write-Host $LoginResponse.OuterXml
} catch {
    Write-Error "Login User failed: $_"
}