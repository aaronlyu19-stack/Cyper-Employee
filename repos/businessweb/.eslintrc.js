// .eslintrc.js
const { getEslintConfig } = require('cooklint');

// type EslintConfig: undefined | 'react' | 'react-ts' | 'typescript' | 'vue' | 'vue-ts' | 'es5'
module.exports = {
  ...getEslintConfig('react-ts'),
  // 此处仅做为自定义规则的支持提示
  // 不推荐大家使用自己的自定义规则（各自定义会导致混乱，应汇总到公共仓库全局统一）
  // 自定义规则在 npx cooklint-cli upgrade 升级时不保留，会被覆盖处理
  globals: {
    UI_RUNTIME_ENV: 'readonly',
    CONTEXT_PATH: 'readonly',
  },
  rules: {
    'no-console': 'off',
  },
};
