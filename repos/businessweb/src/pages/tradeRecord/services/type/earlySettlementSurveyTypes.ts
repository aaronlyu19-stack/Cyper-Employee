/**
 * 提前结清问卷接口类型
 * REQ-34783
 */

/** 通用问卷场景 */
export const EarlySettlementSurveyScene = {
  /** 提前结清 */
  SETTLEMENT: 'SETTLEMENT',
} as const;

/** 通用问卷场景类型 */
export type IEarlySettlementSurveyScene =
  typeof EarlySettlementSurveyScene[keyof typeof EarlySettlementSurveyScene];

/** 提前结清问卷选项 */
export interface IEarlySettlementSurveyOption {
  /** 选项 ID */
  optionId: string;
  /** 选项排序 */
  sortOrder?: number;
  /** 选项展示文案 */
  label: string;
}

/** 提前结清问卷题目 */
export interface IEarlySettlementSurveyQuestion {
  /** 题目 ID */
  questionId: string;
  /** 题目排序 */
  sortOrder?: number;
  /** 题目展示文案 */
  title: string;
  /** 题目选项列表 */
  options: IEarlySettlementSurveyOption[];
}

/** 提前结清问卷数据 */
export interface IEarlySettlementSurvey {
  /** 问卷 ID */
  surveyId: string;
  /** 问卷标题 */
  title?: string;
  /** 问卷说明 */
  description?: string;
  /** 问卷题目列表 */
  questions: IEarlySettlementSurveyQuestion[];
}

/** POST /hbloandeal/survey/fetch */
export interface IFetchEarlySettlementSurveyReq {
  /** 问卷场景 */
  scene: IEarlySettlementSurveyScene;
  /** 业务流水号，前端生成 */
  bizId: string;
  /** 场景业务入参 */
  bizParams: {
    /** 订单号 */
    orderNo: string;
  };
}

/** POST /hbloandeal/survey/fetch */
export interface IFetchEarlySettlementSurveyRes {
  /** 是否展示问卷 */
  showSurvey?: boolean;
  /** 系统降级跳过原因 */
  skipReason?: string;
  /** 问卷数据 */
  survey?: IEarlySettlementSurvey;
}

/** 提前结清问卷已选答案快照，用于埋点和提交前转换 */
export interface IEarlySettlementSurveyAnswer {
  /** 题目 ID */
  questionId: string;
  /** 题目文案 */
  questionTitle: string;
  /** 选项 ID */
  optionId: string;
  /** 选项文案 */
  optionLabel: string;
}

/** 提交给服务端的问卷答案 */
export interface ISubmitEarlySettlementSurveyAnswer {
  /** 题目 ID */
  questionId: string;
  /** 选项 ID */
  optionId: string;
}

/** POST /hbloandeal/survey/submit */
export interface ISubmitEarlySettlementSurveyReq {
  /** 问卷场景 */
  scene: IEarlySettlementSurveyScene;
  /** 业务流水号，前端生成 */
  bizId: string;
  /** 问卷 ID */
  surveyId: string;
  /** 全部题目答案，只传 ID */
  answers: ISubmitEarlySettlementSurveyAnswer[];
}

/** POST /hbloandeal/survey/submit */
export interface ISubmitEarlySettlementSurveyRes {
  /** 是否提交成功 */
  submitted?: boolean;
  /** 是否需要重新试算 */
  needRetrial?: boolean;
}

/** POST /hbloandeal/survey/skip */
export interface ISkipEarlySettlementSurveyReq {
  /** 问卷场景 */
  scene: IEarlySettlementSurveyScene;
  /** 业务流水号，前端生成 */
  bizId: string;
  /** 问卷 ID */
  surveyId: string;
}

/** POST /hbloandeal/survey/skip */
export interface ISkipEarlySettlementSurveyRes {
  /** 是否记录成功 */
  skipped?: boolean;
}
