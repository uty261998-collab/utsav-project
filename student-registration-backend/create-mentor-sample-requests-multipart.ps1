$baseUrl = 'http://localhost:8080/api/mentors/register'

$requests = @(
    @{
        fullName = 'Aarav Sharma'
        email = 'aarav.sharma@example.com'
        password = 'Password123!'
        confirmPassword = 'Password123!'
        expertise = 'Mathematics'
        phone = '9876543210'
        location = 'Delhi'
        availability = 'Weekends'
        bio = 'Experienced math tutor with 8 years of teaching experience.'
        videoUrl = 'https://example.com/video1'
    },
    @{
        fullName = 'Meera Iyer'
        email = 'meera.iyer@example.com'
        password = 'Password123!'
        confirmPassword = 'Password123!'
        expertise = 'Science'
        phone = '9123456780'
        location = 'Bengaluru'
        availability = 'Evenings'
        bio = 'Passionate science mentor helping students build strong fundamentals.'
        videoUrl = 'https://example.com/video2'
    },
    @{
        fullName = 'Rohan Patel'
        email = 'rohan.patel@example.com'
        password = 'Password123!'
        confirmPassword = 'Password123!'
        expertise = 'Computer Science'
        phone = '9988776655'
        location = 'Mumbai'
        availability = 'Weekdays'
        bio = 'Software engineer turned mentor for coding and problem solving.'
        videoUrl = 'https://example.com/video3'
    },
    @{
        fullName = 'Sneha Rao'
        email = 'sneha.rao@example.com'
        password = 'Password123!'
        confirmPassword = 'Password123!'
        expertise = 'English Communication'
        phone = '9765432109'
        location = 'Hyderabad'
        availability = 'Morning'
        bio = 'Communication coach focused on spoken English and interviews.'
        videoUrl = 'https://example.com/video4'
    },
    @{
        fullName = 'Karan Verma'
        email = 'karan.verma@example.com'
        password = 'Password123!'
        confirmPassword = 'Password123!'
        expertise = 'Career Guidance'
        phone = '9556677888'
        location = 'Pune'
        availability = 'Flexible'
        bio = 'Career mentor helping students choose the right academic path.'
        videoUrl = 'https://example.com/video5'
    },
    @{
        fullName = 'Nisha Thomas'
        email = 'nisha.thomas@example.com'
        password = 'Password123!'
        confirmPassword = 'Password123!'
        expertise = 'Psychology'
        phone = '9332211444'
        location = 'Chennai'
        availability = 'Weekend mornings'
        bio = 'Mentor focused on student motivation and stress management.'
        videoUrl = 'https://example.com/video6'
    }
)

foreach ($req in $requests) {
    $args = @('-X', 'POST', $baseUrl)
    foreach ($key in $req.Keys) {
        $args += '-F'
        $args += "$key=$($req[$key])"
    }

    try {
        $output = & curl.exe @args
        Write-Host "Registered: $($req.fullName)"
        Write-Host $output
    }
    catch {
        Write-Host "Failed for $($req.fullName): $($_.Exception.Message)"
    }
}
