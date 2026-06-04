$baseUrl = "http://localhost:8080"
$ErrorActionPreference = "Stop"

Write-Host "======================================================"
Write-Host "STARTING CRUD API INTEGRATION TESTS ON LOCALHOST"
Write-Host "======================================================"

# Helper function to invoke API calls with detailed error output
function Call-API {
    param (
        [string]$Uri,
        [string]$Method = "GET",
        [object]$Body = $null,
        [hashtable]$Headers = @{}
    )
    $req = @{
        Uri = $Uri
        Method = $Method
        Headers = $Headers
    }
    if ($Body) {
        $req["Body"] = ($Body | ConvertTo-Json -Depth 10)
        $req["ContentType"] = "application/json"
    }
    try {
        return Invoke-RestMethod @req
    } catch {
        Write-Host "Request to $Uri failed!" -ForegroundColor Red
        if ($_.Exception.Response) {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $responseBody = $reader.ReadToEnd()
            Write-Host "Response Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
            Write-Host "Response Body: $responseBody" -ForegroundColor Red
        } else {
            Write-Host "Error details: $_" -ForegroundColor Red
        }
        throw $_
    }
}

# Generate unique identifiers to make script repeatable
$rand = Get-Random -Minimum 1000 -Maximum 9999
$studentUsn = "1ST25CS$rand"
$studentEmail = "teststudent$rand@college.com"
$studentAdm = "ADM2025CS$rand"

$facultyEmpId = "EMP$rand"
$facultyEmail = "testfaculty$rand@college.com"

Write-Host "Generated unique test data:"
Write-Host "  - Student: USN=$studentUsn, Email=$studentEmail, Adm=$studentAdm"
Write-Host "  - Faculty: EmpId=$facultyEmpId, Email=$facultyEmail"

# 1. Authenticate as Admin
Write-Host "`n[TEST 1] Authenticating as Admin..."
$authBody = @{
    email = "admin@college.com"
    password = "admin123"
}
$authRes = Call-API -Uri "$baseUrl/api/v1/auth/authenticate" -Method Post -Body $authBody
$token = $authRes.token
Write-Host "SUCCESS: Admin authenticated. Token: $($token.Substring(0, 15))..."

# Headers for subsequent requests
$headers = @{
    Authorization = "Bearer $token"
}

# 2. Get and Verify Users List
Write-Host "`n[TEST 2] Retrieving Users..."
$users = Call-API -Uri "$baseUrl/api/v1/users" -Method Get -Headers $headers
Write-Host "SUCCESS: Retrieved $($users.Count) users."
$users | Select-Object -First 3 | ForEach-Object {
    Write-Host "  - User: $($_.name) ($($_.email)) [Role: $($_.role)]"
}

# 3. Create Student Profile
Write-Host "`n[TEST 3] Creating Student Profile..."
$studentBody = @{
    usn = $studentUsn
    fullName = "Integration Test Student"
    email = $studentEmail
    phone = "+91-9999999999"
    parentName = "Test Parent"
    parentPhone = "+91-9999999998"
    departmentId = 1
    sectionId = 1
    semesterId = 1
    academicYearId = 1
    dob = "2005-05-05"
    gender = "MALE"
    address = "Test Street, Test City"
    admissionNumber = $studentAdm
    password = "password"
}
$student = Call-API -Uri "$baseUrl/api/v1/admin/students" -Method Post -Headers $headers -Body $studentBody
$studentProfileId = $student.id
$studentUserId = $student.user.id
Write-Host "SUCCESS: Student Profile created with ID: $studentProfileId, User ID: $studentUserId"

# 4. Create Faculty Profile
Write-Host "`n[TEST 4] Creating Faculty Profile..."
$facultyBody = @{
    employeeId = $facultyEmpId
    fullName = "Integration Test Faculty"
    email = $facultyEmail
    phone = "+91-8888888888"
    departmentId = 1
    designation = "Senior Lecturer"
    password = "password"
}
$faculty = Call-API -Uri "$baseUrl/api/v1/admin/faculties" -Method Post -Headers $headers -Body $facultyBody
$facultyProfileId = $faculty.id
$facultyUserId = $faculty.user.id
Write-Host "SUCCESS: Faculty Profile created with ID: $facultyProfileId, User ID: $facultyUserId"

# 5. Submit and Retrieve Attendance
Write-Host "`n[TEST 5] Submitting Attendance..."
$attendanceBody = @{
    subjectId = 1
    sectionId = 1
    date = "2026-06-04"
    records = @(
        @{
            studentId = $studentUserId
            status = "PRESENT"
        }
    )
}
$attendance = Call-API -Uri "$baseUrl/api/v1/attendance/submit" -Method Post -Headers $headers -Body $attendanceBody
Write-Host "SUCCESS: Attendance submitted and returned $($attendance.Count) records."

# 6. Create, Retrieve, and Update Assignment
Write-Host "`n[TEST 6] Managing Assignment..."
$assignmentBody = @{
    title = "Integration Test Assignment"
    description = "Test Description"
    deadline = "2026-06-10T12:00:00"
    subject = @{ id = 1 }
    section = @{ id = 1 }
    faculty = @{ id = $facultyUserId }
}
$assignment = Call-API -Uri "$baseUrl/api/v1/assignments" -Method Post -Headers $headers -Body $assignmentBody
$assignmentId = $assignment.id
Write-Host "SUCCESS: Assignment created with ID: $assignmentId"

# Retrieve Assignment
$assignments = Call-API -Uri "$baseUrl/api/v1/assignments" -Method Get -Headers $headers
Write-Host "SUCCESS: Retrieved $($assignments.Count) assignments."

# Update Assignment
$updateBody = @{
    title = "Updated Test Assignment"
    description = "Updated Test Description"
    deadline = "2026-06-12T12:00:00"
}
$updated = Call-API -Uri "$baseUrl/api/v1/assignments/$assignmentId" -Method Put -Headers $headers -Body $updateBody
Write-Host "SUCCESS: Assignment updated. New Title: $($updated.title)"

# 7. Create, Retrieve, and Update Event
Write-Host "`n[TEST 7] Managing Event..."
$eventBody = @{
    title = "Integration Test Event"
    description = "Test Event Description"
    date = "2026-06-15T10:00:00"
    location = "Main Auditorium"
}
$event = Call-API -Uri "$baseUrl/api/v1/events" -Method Post -Headers $headers -Body $eventBody
$eventId = $event.id
Write-Host "SUCCESS: Event created with ID: $eventId"

# Retrieve Events
$events = Call-API -Uri "$baseUrl/api/v1/events" -Method Get -Headers $headers
Write-Host "SUCCESS: Retrieved $($events.Count) events."

# Update Event
$eventUpdateBody = @{
    title = "Updated Test Event"
    description = "Updated Event Description"
    date = "2026-06-16T10:00:00"
    location = "Seminar Hall 2"
}
$updatedEvent = Call-API -Uri "$baseUrl/api/v1/events/$eventId" -Method Put -Headers $headers -Body $eventUpdateBody
Write-Host "SUCCESS: Event updated. New Location: $($updatedEvent.location)"

# 8. Create, Retrieve, and Update Placement
Write-Host "`n[TEST 8] Managing Placement..."
$placementBody = @{
    company = "Integration Test Corp"
    roleName = "Test Analyst"
    packageInfo = "12 LPA"
    eligibility = "CGPA > 7.0"
    deadline = "2026-06-20T23:59:59"
}
$placement = Call-API -Uri "$baseUrl/api/v1/placements" -Method Post -Headers $headers -Body $placementBody
$placementId = $placement.id
Write-Host "SUCCESS: Placement created with ID: $placementId"

# Retrieve Placements
$placements = Call-API -Uri "$baseUrl/api/v1/placements" -Method Get -Headers $headers
Write-Host "SUCCESS: Retrieved $($placements.Count) placements."

# Update Placement
$placementUpdateBody = @{
    company = "Integration Test Corp"
    roleName = "Senior Test Analyst"
    packageInfo = "15 LPA"
    eligibility = "CGPA > 7.5"
    deadline = "2026-06-22T23:59:59"
}
$updatedPlacement = Call-API -Uri "$baseUrl/api/v1/placements/$placementId" -Method Put -Headers $headers -Body $placementUpdateBody
Write-Host "SUCCESS: Placement updated. New Role: $($updatedPlacement.roleName)"

# 9. Clean up created test entities (Delete operations)
Write-Host "`n[TEST 9] Cleaning Up Test Resources..."

# Delete Placement
$delRes = Call-API -Uri "$baseUrl/api/v1/placements/$placementId" -Method Delete -Headers $headers
Write-Host "SUCCESS: Cleaned up Placement."

# Delete Event
$delRes = Call-API -Uri "$baseUrl/api/v1/events/$eventId" -Method Delete -Headers $headers
Write-Host "SUCCESS: Cleaned up Event."

# Delete Assignment
$delRes = Call-API -Uri "$baseUrl/api/v1/assignments/$assignmentId" -Method Delete -Headers $headers
Write-Host "SUCCESS: Cleaned up Assignment."

# Delete Faculty Profile
$delRes = Call-API -Uri "$baseUrl/api/v1/admin/faculties/$facultyProfileId" -Method Delete -Headers $headers
Write-Host "SUCCESS: Cleaned up Faculty profile and user."

# Delete Student Profile
$delRes = Call-API -Uri "$baseUrl/api/v1/admin/students/$studentProfileId" -Method Delete -Headers $headers
Write-Host "SUCCESS: Cleaned up Student profile and user."

Write-Host "`n======================================================"
Write-Host "ALL REST API CRUD INTEGRATION TESTS PASSED SUCCESSFULLY!"
Write-Host "======================================================"
