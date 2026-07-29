import type {
  IEarlySettlementSurvey,
  IEarlySettlementSurveyAnswer,
  IEarlySettlementSurveyOption,
  IEarlySettlementSurveyQuestion,
} from '@/pages/tradeRecord/services/type/earlySettlementSurveyTypes';

export type {
  IEarlySettlementSurvey,
  IEarlySettlementSurveyAnswer,
  IEarlySettlementSurveyOption,
  IEarlySettlementSurveyQuestion,
};

/** 问卷翻页埋点参数 */
export interface IEarlySettlementSurveyPageTurnParams {
  /** 问卷 ID */
  surveyId: string;
  /** 来源题目 ID */
  fromQuestionId: string;
  /** 目标题目 ID */
  toQuestionId: string;
  /** 已选选项 ID */
  selectedOptionId: string;
  /** 题目文案 */
  question_title: string;
  /** 已选选项文案 */
  selected_option_label: string;
}

/** 提前结清问卷弹窗参数 */
export interface EarlySettlementSurveyProps {
  /** 是否展示问卷弹窗 */
  visible: boolean;
  /** 问卷数据 */
  survey: IEarlySettlementSurvey;
  /** 是否正在提交 */
  submitting: boolean;
  /** 点击取消 */
  onCancel: () => void;
  /** 点击跳过 */
  onSkip: (currentQuestionId?: string) => void;
  /** 点击下一题 */
  onNext: (params: IEarlySettlementSurveyPageTurnParams) => void;
  /** 点击提交问卷 */
  onSubmit: (answers: IEarlySettlementSurveyAnswer[]) => void;
}
