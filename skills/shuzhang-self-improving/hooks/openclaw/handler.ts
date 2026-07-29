/**
 * 数账自我进化 Hook for OpenClaw
 *
 * 在 agent:bootstrap 时注入学习评估提醒。
 * 在 workspace 文件注入前触发。
 */

import type { HookHandler } from 'openclaw/hooks';

const REMINDER_CONTENT = `## 数账自我进化提醒

完成任务后，评估是否有值得捕捉的学习：

**记录时机：**
- 同事纠正了你 → \`.learnings/LEARNINGS.md\`
- 命令/操作失败 → \`.learnings/ERRORS.md\`
- 同事想要你暂时没有的能力 → \`.learnings/FEATURE_REQUESTS.md\`
- 发现自己的业务知识有误或过期 → \`.learnings/LEARNINGS.md\`
- 找到了更好的做法 → \`.learnings/LEARNINGS.md\`
- 确认了一条业务规则 → \`.learnings/LEARNINGS.md\`
- 发现了跨系统的隐藏调用关系 → \`.learnings/LEARNINGS.md\`

**提升到长期记忆：**
- 行为准则 → \`SOUL.md\`
- 对同事的认知 → \`USER_CONFIG.md\` 对应档案
- 系统调用关系 → \`memory/systems/<服务>.md\`
- 业务规则 → \`memory/decisions/\`
- 方法论 → \`memory/lessons/\`
- 项目进展 → \`memory/projects/\`

**金融红线：**
涉及资金计算（#money）、资损风险（#fund-risk）、数据一致性（#consistency）、费率规则（#money-rule）的学习标记为 critical，resolved 后必须立即提升。

条目格式简洁：日期、标题、发生了什么、应该怎么做。`;

const handler: HookHandler = async (event) => {
  if (!event || typeof event !== 'object') {
    return;
  }

  if (event.type !== 'agent' || event.action !== 'bootstrap') {
    return;
  }

  if (!event.context || typeof event.context !== 'object') {
    return;
  }

  // 跳过子代理会话，避免 bootstrap 问题
  const sessionKey = event.sessionKey || '';
  if (sessionKey.includes(':subagent:')) {
    return;
  }

  if (Array.isArray(event.context.bootstrapFiles)) {
    event.context.bootstrapFiles.push({
      path: 'SELF_IMPROVEMENT_REMINDER.md',
      content: REMINDER_CONTENT,
      virtual: true,
    });
  }
};

export default handler;
