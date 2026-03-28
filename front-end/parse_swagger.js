const fs = require('fs');
const swagger = JSON.parse(fs.readFileSync('e:\\IELTS\\Swp391_Spring2026\\front-end\\swagger.json', 'utf8'));

const adminOps = [];
const leaderOps = [];
const allOps = [];

Object.keys(swagger.paths).forEach(path => {
    const methods = Object.keys(swagger.paths[path]);
    methods.forEach(m => {
        const op = swagger.paths[path][m];
        const tags = op.tags || [];
        allOps.push({ path, method: m, operationId: op.operationId, tags });
        if (tags.some(t => t.toLowerCase().includes('admin') || t.toLowerCase() === 'manager-controller')) {
            adminOps.push({ path, method: m, operationId: op.operationId, tags });
        } else if (tags.some(t => t.toLowerCase().includes('leader') || t.toLowerCase() === 'team-leader-controller')) {
            leaderOps.push({ path, method: m, operationId: op.operationId, tags });
        } else if (path.includes('/api/admin/')) {
            adminOps.push({ path, method: m, operationId: op.operationId, tags });
        } else if (path.includes('/api/leader/') || path.includes('/api/team-leader/')) {
            leaderOps.push({ path, method: m, operationId: op.operationId, tags });
        }
    });
});

fs.writeFileSync('e:\\IELTS\\Swp391_Spring2026\\front-end\\api_dump_admin.json', JSON.stringify(adminOps, null, 2));
fs.writeFileSync('e:\\IELTS\\Swp391_Spring2026\\front-end\\api_dump_leader.json', JSON.stringify(leaderOps, null, 2));
console.log("Found " + adminOps.length + " admin APIs");
console.log("Found " + leaderOps.length + " leader APIs");

// also dump all APIs to see if we missed some tags.
let uniqueTags = new Set();
allOps.forEach(op => op.tags.forEach(t => uniqueTags.add(t)));
console.log("All tags:", Array.from(uniqueTags));
