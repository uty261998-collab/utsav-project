const { execSync, exec } = require('child_process');
const fs = require('fs');
const path = require('path');

const files = [
    "admin-login.html", "admission-detail.html", "admission-info.html", 
    "book-session.html", "mentor-admin.html", "mentor-dashboard.html", 
    "mentor-profile.html", "mentor-register.html", "mentors.html", 
    "student-dashboard.html", "student-register.html", 
    "student-registeration.html", "submit-story.html", 
    "toppers.html", "website.html"
];

const PORT = 8081;
let server;

async function runAudits() {
    console.log("Starting local server...");
    server = exec(`npx http-server -p ${PORT}`, { cwd: __dirname });
    
    // wait a few seconds for server to start
    await new Promise(r => setTimeout(r, 3000));
    
    let report = "# Lighthouse Audit Report\n\n| Page | Performance | Accessibility | Best Practices | SEO |\n|---|---|---|---|---|\n";
    
    for (const file of files) {
        console.log(`Auditing ${file}...`);
        try {
            const url = `http://localhost:${PORT}/${file}`;
            const outPath = path.join(__dirname, `lighthouse-${file}.json`);
            
            // run lighthouse
            execSync(`npx lighthouse ${url} --output json --output-path ${outPath} --chrome-flags="--headless"`, { stdio: 'inherit' });
            
            // read json and extract scores
            const data = JSON.parse(fs.readFileSync(outPath, 'utf8'));
            const perf = data.categories.performance?.score * 100 || 0;
            const a11y = data.categories.accessibility?.score * 100 || 0;
            const bp = data.categories['best-practices']?.score * 100 || 0;
            const seo = data.categories.seo?.score * 100 || 0;
            
            report += `| ${file} | ${perf} | ${a11y} | ${bp} | ${seo} |\n`;
            
            // clean up json
            fs.unlinkSync(outPath);
        } catch (e) {
            console.error(`Failed to audit ${file}:`, e.message);
            report += `| ${file} | Error | Error | Error | Error |\n`;
        }
    }
    
    fs.writeFileSync(path.join(__dirname, 'lighthouse-summary.md'), report);
    console.log("Audit complete. Summary written to lighthouse-summary.md");
    
    server.kill();
    process.exit(0);
}

runAudits();
