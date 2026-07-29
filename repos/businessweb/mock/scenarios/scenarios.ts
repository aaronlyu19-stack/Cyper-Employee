import amcAdditional from './mockScenario/amcAdditional/index';
import amcPendingAmount from './mockScenario/amcPendingAmount/index';
import member from './mockScenario/member/index';
import onlyAmc from './mockScenario/onlyAmc/index';
import flowTrack from './mockScenario/REQ-34274/index';
import req34275 from './mockScenario/REQ-34275/index';
import req34389 from './mockScenario/REQ-34389/index';
import req34684 from './mockScenario/REQ-34684/index';
import req34783 from './mockScenario/REQ-34783/index';
import { ScenarioConfig } from './types';

/**
 * 场景配置映射表
 * key: mockScenario 的值
 * value: 场景配置
 */
export const scenariosConfig: Record<string, ScenarioConfig> = {
  // 收银台 仅显示AMC金额场景（不可修改金额，仅展示）: http://localhost:8000/repayment-confirm?mockScenario=scenario-onlyAmc
  'scenario-onlyAmc': onlyAmc,
  // 收银台 显示AMC金额和主金额场景, 可修改金额场景: http://localhost:8000/repayment-confirm?mockScenario=scenario-amcAdditional
  'scenario-amcAdditional': amcAdditional,
  // 借款详情页 有amc费用待还: http://localhost:8000/tradeRecord-loanDetail?mockScenario=scenario-amcPendingAmount
  'scenario-amcPendingAmount': amcPendingAmount,
  // 还款至合作机构场景 REQ-34389: http://localhost:8000/repayment-cooperationRepay?mockScenario=scenario-REQ-34389&stageOrderNo=TEST001&maxRepayAmount=200000
  'scenario-REQ-34389': req34389,
  // 还款至合作机构-动码签约 REQ-34684: http://localhost:8001/repayment-cooperationRepay?mockScenario=scenario-REQ-34684&stageOrderNo=TEST001&maxRepayAmount=200000
  'scenario-REQ-34684': req34684,
  // 借还详情页 提前结清问卷流程 REQ-34783: http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783
  // 提前结清预校验失败: http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockRepayPreCheckFail=true
  // 提交问卷一直失败: http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySubmitFail=true
  // 提交问卷前三次失败第四次成功: http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySubmitFailTimes=3
  // 跳过问卷一直失败: http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySkipFail=true
  // 跳过问卷前三次失败第四次成功: http://localhost:8000/tradeRecord-loanDetail?orderNo=REQ-34783-order&mockScenario=scenario-REQ-34783&mockSurveySkipFailTimes=3
  'scenario-REQ-34783': req34783,
  // 收银台 百融还款优化: http://localhost:8000/repayment-confirm?mockScenario=scenario-req34275
  'scenario-req34275': req34275,
  // 还款结果页 显示会员营销banner和弹窗、保险搭售弹窗: http://localhost:8000/repayment-result?mockScenario=scenario-member
  'scenario-member': member,
  // 提前结清实验支持
  // http://localhost:8000/tradeRecord-loanDetail?mockScenario=scenario-flowTrack
  // http://localhost:8000/repayment?mockScenario=scenario-flowTrack
  // http://localhost:8000/repayment-confirm?mockScenario=scenario-flowTrack
  'scenario-flowTrack': flowTrack,
};

/**
 * 获取场景配置
 * @param mockScenario - 场景值
 * @returns 场景配置，如果没有匹配的场景则返回 null
 */
export function getScenarioConfig(mockScenario: string): ScenarioConfig | null {
  return scenariosConfig[mockScenario] || null;
}
