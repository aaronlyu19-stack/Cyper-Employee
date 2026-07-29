// .commitlintrc.js
const { getCommitlintConfig } = require('cooklint');

// type-enum:
// ['feat', 'fix', 'docs', 'style', 'refactor', 'pref', 'test', 'build', 'chore', 'ci', 'revert']
module.exports = getCommitlintConfig();
