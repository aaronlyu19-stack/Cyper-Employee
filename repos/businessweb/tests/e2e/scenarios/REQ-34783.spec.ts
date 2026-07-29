import type { Page } from '@playwright/test';
import { expect, test } from '@playwright/test';

import { waitForApiAndGetJson } from '../helpers/test-helpers';
import { API_PATHS, SELECTORS } from '../selectors.config';

type ITrackEvent = Record<string, any>;

declare global {
  interface Window {
    __REQ_34783_TRACK_EVENTS__?: ITrackEvent[];
    __REQ_34783_H5A_HOOKED__?: boolean;
    h5a?: (...args: any[]) => unknown;
    __REQ_34783_TRACK_TIMER__?: number;
  }
}

const SURVEY_FETCH_RESPONSE = {
  success: true,
  code: '0000',
  message: '成功',
  data: {
    showSurvey: true,
    survey: {
      surveyId: 'survey-REQ-34783',
      title: '提前结清原因调研',
      description: '请选择您本次提前结清的主要原因',
      questions: [
        {
          questionId: 'question-1',
          sortOrder: 1,
          title: '您为什么选择提前结清？',
          options: [
            { optionId: 'option-1-1', sortOrder: 1, label: '降低利息成本' },
            { optionId: 'option-1-2', sortOrder: 2, label: '资金安排变化' },
          ],
        },
        {
          questionId: 'question-2',
          sortOrder: 2,
          title: '您后续是否还会使用借款服务？',
          options: [
            { optionId: 'option-2-1', sortOrder: 1, label: '会继续使用' },
            { optionId: 'option-2-2', sortOrder: 2, label: '暂时不需要' },
          ],
        },
      ],
    },
  },
};

const SCROLL_SURVEY_FETCH_RESPONSE = {
  success: true,
  code: '0000',
  message: '成功',
  data: {
    showSurvey: true,
    survey: {
      surveyId: 'survey-REQ-34783-scroll',
      title: '提前结清原因调研',
      description: '请选择您本次提前结清的主要原因',
      questions: [
        {
          questionId: 'scroll-question-1',
          sortOrder: 1,
          title:
            '这是一道用于验证滚动条行为的长题目，题目内容较长且选项数量较多，需要让中部内容区出现可滚动状态',
          options: Array.from({ length: 7 }, (_, index) => ({
            optionId: `scroll-option-1-${index + 1}`,
            sortOrder: index + 1,
            label: `第${
              index + 1
            }个较长选项，用于撑高中部内容区域并验证滚动条随内容滚动移动`,
          })),
        },
        {
          questionId: 'scroll-question-2',
          sortOrder: 2,
          title: '短题目',
          options: [
            { optionId: 'scroll-option-2-1', sortOrder: 1, label: '会' },
            { optionId: 'scroll-option-2-2', sortOrder: 2, label: '不会' },
          ],
        },
        {
          questionId: 'scroll-question-3',
          sortOrder: 3,
          title:
            '切换到另一个长题目时，需要恢复到顶部展示，不能继承上一题的滚动位置',
          options: Array.from({ length: 7 }, (_, index) => ({
            optionId: `scroll-option-3-${index + 1}`,
            sortOrder: index + 1,
            label: `第${
              index + 1
            }个长选项，用于验证切题后滚动条滑块从顶部重新开始`,
          })),
        },
      ],
    },
  },
};

const SUBMIT_SUCCESS_RESPONSE = {
  success: true,
  code: '0000',
  message: '成功',
  data: { submitted: true, needRetrial: true },
};

const SKIP_SUCCESS_RESPONSE = {
  success: true,
  code: '0000',
  message: '成功',
  data: { skipped: true },
};

const EXPECTED_SURVEY_EVENT_NAMES = [
  'settle_survey_show',
  'settle_survey_page_turn',
  'settle_survey_submit',
] as const;

// 后续如需恢复为视口比例高度，可启用以下设计稿比例常量。
// const DESIGN_VIEWPORT_HEIGHT = 812;
// const DESIGN_SURVEY_MODAL_HEIGHT = 607;
// const SURVEY_MODAL_HEIGHT_RATIO =
//   DESIGN_SURVEY_MODAL_HEIGHT / DESIGN_VIEWPORT_HEIGHT;

const TRACK_STORAGE_KEY = 'REQ_34783_TRACK_EVENTS';

const setupTrackCollector = async (page: Page) => {
  await page.addInitScript((storageKey) => {
    window.__REQ_34783_TRACK_EVENTS__ = [];
    if (!window.localStorage?.getItem(storageKey)) {
      window.localStorage?.setItem(storageKey, '[]');
    }

    const recordTrackEvent = (event: ITrackEvent) => {
      window.__REQ_34783_TRACK_EVENTS__ =
        window.__REQ_34783_TRACK_EVENTS__ || [];
      window.__REQ_34783_TRACK_EVENTS__.push(event);

      try {
        const storageEvents = JSON.parse(
          window.localStorage?.getItem(storageKey) || '[]',
        );
        storageEvents.push(event);
        window.localStorage?.setItem(storageKey, JSON.stringify(storageEvents));
      } catch (error) {
        window.localStorage?.setItem(storageKey, JSON.stringify([event]));
      }
    };

    const hideVConsole = () => {
      document
        .querySelectorAll<HTMLElement>('#__vconsole .vc-switch')
        .forEach((element) => {
          element.style.display = 'none';
          element.style.pointerEvents = 'none';
        });
    };

    const hookTrack = () => {
      if (
        typeof window.h5a === 'function' &&
        !window.__REQ_34783_H5A_HOOKED__
      ) {
        const originalH5a = window.h5a;
        const h5aWrapper = (...args: any[]) => {
          const eventName = args.find(
            (item) =>
              typeof item === 'string' && item.includes('settle_survey_'),
          );
          if (eventName) {
            recordTrackEvent({ eventName, rawArgs: args });
          }
          return originalH5a(...args);
        };
        (h5aWrapper as any).q = (originalH5a as any).q || [];
        (h5aWrapper as any).l = (originalH5a as any).l;
        window.h5a = h5aWrapper;
        window.__REQ_34783_H5A_HOOKED__ = true;
      }

      const ShuheAPI = (window as any).S;
      if (!ShuheAPI || ShuheAPI.__REQ_34783_TRACK_HOOKED__) {
        return;
      }

      const originalTrack =
        typeof ShuheAPI.track === 'function'
          ? ShuheAPI.track.bind(ShuheAPI)
          : undefined;

      ShuheAPI.track = (params: ITrackEvent) => {
        recordTrackEvent(params);
        return originalTrack?.(params);
      };
      ShuheAPI.__REQ_34783_TRACK_HOOKED__ = true;
    };

    hookTrack();
    hideVConsole();
    window.__REQ_34783_TRACK_TIMER__ = window.setInterval(() => {
      hookTrack();
      hideVConsole();
    }, 50);
  }, TRACK_STORAGE_KEY);
};

const cleanupTrackCollector = async (page: Page) => {
  await page
    .evaluate((storageKey) => {
      if (window.__REQ_34783_TRACK_TIMER__) {
        window.clearInterval(window.__REQ_34783_TRACK_TIMER__);
        delete window.__REQ_34783_TRACK_TIMER__;
      }
      window.localStorage?.removeItem(storageKey);
    }, TRACK_STORAGE_KEY)
    .catch(() => undefined);
};

const getTrackEvents = async (page: Page): Promise<ITrackEvent[]> => {
  return page.evaluate((storageKey) => {
    return JSON.parse(window.localStorage?.getItem(storageKey) || '[]');
  }, TRACK_STORAGE_KEY);
};

const findTrackEvent = (
  events: ITrackEvent[],
  eventName: string,
): ITrackEvent | undefined => {
  return events.find((event) => event.eventName === eventName);
};

const expectTrackEventNameOnly = (event: ITrackEvent | undefined) => {
  expect(event, '未采集到预期埋点事件').toBeTruthy();
  expect(event?.eventName).toBeTruthy();
  expect(event).not.toHaveProperty('eventKey');
};

/**
 * scenario-REQ-34783: 提前结清问卷流程
 *
 * 测试内容：
 * - 点击借还详情页提前结清按钮后展示问卷弹窗
 * - 选择问卷选项后进入下一题并提交
 * - 跳过问卷时调用跳过接口并关闭弹窗
 */
test.describe('scenario-REQ-34783: 提前结清问卷流程', () => {
  test.describe.configure({ mode: 'serial' });

  test.beforeEach(async ({ page }) => {
    await setupTrackCollector(page);

    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
      (route) => route.fulfill({ json: SURVEY_FETCH_RESPONSE }),
    );
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SUBMIT}**`,
      (route) => route.fulfill({ json: SUBMIT_SUCCESS_RESPONSE }),
    );
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SKIP}**`,
      (route) => route.fulfill({ json: SKIP_SUCCESS_RESPONSE }),
    );
  });

  test.afterEach(async ({ page }) => {
    await cleanupTrackCollector(page);
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清
   * 2. 选择第一题进入第二题
   * 3. 选择第二题并提交问卷
   *
   * 验证点：
   * - 点击提前结清先调用 repayPreCheck，校验通过后才获取问卷
   * - 提交问卷前不调用 repayCheckSubmit，提交后才继续还款试算
   * - 问卷弹窗展示并按题目推进
   * - 提交接口收到两题答案
   * - 问卷曝光、翻页、提交埋点使用 eventName 且不携带 eventKey
   */
  test('完成问卷并提交后关闭弹窗并上报埋点', async ({ page }) => {
    const requestOrder: string[] = [];
    page.on('request', (request) => {
      const url = request.url();
      if (url.includes(API_PATHS.REPAY_PRE_CHECK)) {
        requestOrder.push('repay-pre-check');
      }
      if (url.includes(API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH)) {
        requestOrder.push('survey-fetch');
      }
      if (url.includes(API_PATHS.REPAY_CHECK_SUBMIT)) {
        requestOrder.push('repay-check-submit');
      }
    });

    await page.goto(
      '/tradeRecord-loanDetail?uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    await expect(bottomButton).toBeVisible();
    await expect(bottomButton).toHaveText('提前结清');

    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH,
    );
    const surveyFetchRequestPromise = page.waitForRequest(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
    );

    await bottomButton.click();

    const repayPreCheckResponse = await repayPreCheckResponsePromise;
    expect(repayPreCheckResponse?.success).toBe(true);

    const surveyFetchRequest = await surveyFetchRequestPromise;
    const surveyFetchBody = surveyFetchRequest.postDataJSON();
    expect(surveyFetchBody).toMatchObject({
      scene: 'SETTLEMENT',
      bizParams: {
        orderNo: 'REQ-34783-order',
      },
    });
    expect(typeof surveyFetchBody.bizId).toBe('string');
    expect(surveyFetchBody.bizId.length).toBeGreaterThan(0);
    expect(surveyFetchBody).not.toHaveProperty('flowId');
    expect(surveyFetchBody).not.toHaveProperty('repayParams');
    const surveyBizId = surveyFetchBody.bizId;

    const surveyFetchResponse = await surveyFetchResponsePromise;
    expect(surveyFetchResponse?.data?.showSurvey).toBe(true);
    expect(requestOrder.slice(0, 2)).toEqual([
      'repay-pre-check',
      'survey-fetch',
    ]);
    expect(requestOrder).not.toContain('repay-check-submit');

    // 后续如需恢复为视口比例高度，可启用以下断言计算。
    // const viewportHeight = page.viewportSize()?.height || DESIGN_VIEWPORT_HEIGHT;
    // const expectedModalHeight = Math.round(
    //   viewportHeight * SURVEY_MODAL_HEIGHT_RATIO,
    // );
    const surveyModal = page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY);
    await expect(surveyModal).toBeVisible();
    await expect
      .poll(async () => {
        const box = await surveyModal.boundingBox();
        return Math.round(box?.height || 0);
      })
      .toBe(607);
    await expect
      .poll(async () => {
        const box = await page
          .locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_QUESTION_CARD)
          .boundingBox();
        return Math.round(box?.height || 0);
      })
      .toBeGreaterThanOrEqual(360);
    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_QUESTION_TITLE),
    ).toHaveText('您为什么选择提前结清？');

    await page
      .locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_OPTION)
      .first()
      .click();
    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_NEXT),
    ).toBeEnabled();
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_NEXT).click();

    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_QUESTION_TITLE),
    ).toHaveText('您后续是否还会使用借款服务？');

    const submitRequestPromise = page.waitForRequest(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SUBMIT}**`,
    );
    const repayCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_CHECK_SUBMIT,
    );

    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_OPTION).nth(1).click();
    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_SUBMIT),
    ).toBeEnabled();
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_SUBMIT).click();

    const submitRequest = await submitRequestPromise;
    const submitBody = submitRequest.postDataJSON();
    expect(submitBody).toMatchObject({
      scene: 'SETTLEMENT',
      bizId: surveyBizId,
      surveyId: 'survey-REQ-34783',
      answers: [
        {
          questionId: 'question-1',
          optionId: 'option-1-1',
        },
        {
          questionId: 'question-2',
          optionId: 'option-2-2',
        },
      ],
    });
    expect(submitBody).not.toHaveProperty('flowId');
    expect(submitBody.answers[0]).not.toHaveProperty('questionTitle');
    expect(submitBody.answers[0]).not.toHaveProperty('optionLabel');
    const repayCheckResponse = await repayCheckResponsePromise;
    expect(repayCheckResponse?.behaviorId).toBe('REQ-34783-flow-id');
    expect(requestOrder).toEqual([
      'repay-pre-check',
      'survey-fetch',
      'repay-check-submit',
    ]);

    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();

    const trackEvents = await getTrackEvents(page);
    EXPECTED_SURVEY_EVENT_NAMES.forEach((eventName) => {
      expectTrackEventNameOnly(findTrackEvent(trackEvents, eventName));
    });

    const showEvent = findTrackEvent(trackEvents, 'settle_survey_show');
    expect(showEvent).toMatchObject({
      surveyId: 'survey-REQ-34783',
      questionCount: 2,
      isshow: true,
    });

    const pageTurnEvent = findTrackEvent(
      trackEvents,
      'settle_survey_page_turn',
    );
    expect(pageTurnEvent).toMatchObject({
      surveyId: 'survey-REQ-34783',
      fromQuestionId: 'question-1',
      toQuestionId: 'question-2',
      selectedOptionId: 'option-1-1',
      question_title: '您为什么选择提前结清？',
      selected_option_label: '降低利息成本',
    });

    const submitEvent = findTrackEvent(trackEvents, 'settle_survey_submit');
    expect(submitEvent?.surveyId).toBe('survey-REQ-34783');
    expect(submitEvent?.answers).toEqual([
      {
        questionId: 'question-1',
        selectedOptionId: 'option-1-1',
        optionLabel: '降低利息成本',
        question_title: '您为什么选择提前结清？',
        selected_option_label: '降低利息成本',
      },
      {
        questionId: 'question-2',
        selectedOptionId: 'option-2-2',
        optionLabel: '暂时不需要',
        question_title: '您后续是否还会使用借款服务？',
        selected_option_label: '暂时不需要',
      },
    ]);
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清
   * 2. 模拟 repayPreCheck 请求失败
   *
   * 验证点：
   * - 预校验失败后提示用户
   * - 不获取问卷
   * - 不调用 repayCheckSubmit
   */
  test('提前结清预校验失败时停止问卷和还款流程', async ({ page }) => {
    let surveyFetchCount = 0;
    let repayCheckSubmitCount = 0;

    page.on('request', (request) => {
      const url = request.url();
      if (url.includes(API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH)) {
        surveyFetchCount += 1;
      }
      if (url.includes(API_PATHS.REPAY_CHECK_SUBMIT)) {
        repayCheckSubmitCount += 1;
      }
    });

    await page.route(`**/${API_PATHS.REPAY_PRE_CHECK}**`, (route) =>
      route.fulfill({
        status: 500,
        json: {
          code: 'REQ_34783_REPAY_PRE_CHECK_FAIL',
          message: '模拟预校验失败',
          data: null,
        },
      }),
    );

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    await expect(bottomButton).toBeVisible();

    const repayPreCheckResponsePromise = page.waitForResponse((response) =>
      response.url().includes(API_PATHS.REPAY_PRE_CHECK),
    );

    await bottomButton.click();

    const repayPreCheckResponse = await repayPreCheckResponsePromise;
    expect(repayPreCheckResponse.status()).toBe(500);
    await expect(
      page.getByText('模拟预校验失败', { exact: true }).first(),
    ).toBeVisible();

    await page.waitForTimeout(800);
    expect(surveyFetchCount).toBe(0);
    expect(repayCheckSubmitCount).toBe(0);
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清
   * 2. 预校验通过后模拟问卷获取失败
   *
   * 验证点：
   * - 问卷获取失败不展示问卷
   * - 系统降级后继续调用 repayCheckSubmit
   */
  test('问卷获取失败时降级继续还款流程', async ({ page }) => {
    const requestOrder: string[] = [];

    page.on('request', (request) => {
      const url = request.url();
      if (url.includes(API_PATHS.REPAY_PRE_CHECK)) {
        requestOrder.push('repay-pre-check');
      }
      if (url.includes(API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH)) {
        requestOrder.push('survey-fetch');
      }
      if (url.includes(API_PATHS.REPAY_CHECK_SUBMIT)) {
        requestOrder.push('repay-check-submit');
      }
    });

    await page.unroute(`**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`);
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
      (route) => route.abort('failed'),
    );

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchRequestPromise = page.waitForRequest((request) =>
      request.url().includes(API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH),
    );
    const repayCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_CHECK_SUBMIT,
    );

    await bottomButton.click();

    const repayPreCheckResponse = await repayPreCheckResponsePromise;
    expect(repayPreCheckResponse?.success).toBe(true);
    await surveyFetchRequestPromise;
    const repayCheckResponse = await repayCheckResponsePromise;
    expect(repayCheckResponse?.behaviorId).toBe('REQ-34783-flow-id');
    expect(requestOrder).toEqual([
      'repay-pre-check',
      'survey-fetch',
      'repay-check-submit',
    ]);
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();

    const systemSkipEvent = findTrackEvent(
      await getTrackEvents(page),
      'settle_survey_skip',
    );
    expectTrackEventNameOnly(systemSkipEvent);
    expect(systemSkipEvent).toMatchObject({
      skipReason: 'fetch_error',
    });
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清
   * 2. 预校验通过后模拟问卷策略不展示
   *
   * 验证点：
   * - 策略不展示时不弹问卷
   * - 继续调用 repayCheckSubmit
   */
  test('问卷策略不展示时继续还款流程', async ({ page }) => {
    await page.unroute(`**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`);
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
      (route) =>
        route.fulfill({
          status: 200,
          json: {
            success: true,
            code: '0000',
            message: '成功',
            data: {
              showSurvey: false,
              skipReason: 'strategy_not_show',
              survey: null,
            },
          },
        }),
    );

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH,
    );
    const repayCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_CHECK_SUBMIT,
    );

    await bottomButton.click();

    const repayPreCheckResponse = await repayPreCheckResponsePromise;
    expect(repayPreCheckResponse?.success).toBe(true);
    const surveyFetchResponse = await surveyFetchResponsePromise;
    expect(surveyFetchResponse?.data?.showSurvey).toBe(false);
    const repayCheckResponse = await repayCheckResponsePromise;
    expect(repayCheckResponse?.behaviorId).toBe('REQ-34783-flow-id');
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();

    const systemSkipEvent = findTrackEvent(
      await getTrackEvents(page),
      'settle_survey_skip',
    );
    expectTrackEventNameOnly(systemSkipEvent);
    expect(systemSkipEvent).toMatchObject({
      skipReason: 'strategy_not_show',
    });
  });

  /**
   * 测试步骤：
   * 1. 使用长题 / 短题 / 长题问卷数据触发弹窗
   * 2. 第一题滚动到底部后进入短题
   * 3. 短题进入下一道长题
   *
   * 验证点：
   * - 长题滚到底时滚动条滑块不会进入题目卡片 margin-bottom 留白
   * - 切到不可滚动题目时隐藏滚动条
   * - 切到仍可滚动题目时滚动条恢复到顶部
   */
  test('切换题目时重置滚动条状态', async ({ page }) => {
    await page.unroute(`**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`);
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
      (route) => route.fulfill({ json: SCROLL_SURVEY_FETCH_RESPONSE }),
    );

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH,
    );

    await bottomButton.click();
    await repayPreCheckResponsePromise;
    await surveyFetchResponsePromise;

    const cardWrapper = page.locator(
      SELECTORS.EARLY_SETTLEMENT_SURVEY_CARD_WRAPPER,
    );
    const scrollIndicator = page.locator(
      SELECTORS.EARLY_SETTLEMENT_SURVEY_SCROLL_INDICATOR,
    );
    const scrollThumb = page.locator(
      SELECTORS.EARLY_SETTLEMENT_SURVEY_SCROLL_THUMB,
    );

    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_QUESTION_TITLE),
    ).toHaveText(SCROLL_SURVEY_FETCH_RESPONSE.data.survey.questions[0].title);
    await expect(scrollIndicator).toBeVisible();

    await page
      .locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_OPTION)
      .first()
      .click();
    const firstQuestionScrollState = await cardWrapper.evaluate((element) => {
      element.scrollTop = element.scrollHeight;
      element.dispatchEvent(new Event('scroll'));
      return {
        canScroll: element.scrollHeight > element.clientHeight,
        scrollTop: element.scrollTop,
      };
    });
    expect(firstQuestionScrollState.canScroll).toBe(true);
    expect(firstQuestionScrollState.scrollTop).toBeGreaterThan(0);
    await expect
      .poll(() =>
        page.evaluate(() => {
          const cardWrapper = document.querySelector<HTMLElement>(
            '[data-testid="early-settlement-survey-card-wrapper"]',
          );
          const questionCard = document.querySelector<HTMLElement>(
            '[data-testid="early-settlement-survey-question-card"]',
          );
          const scrollThumb = document.querySelector<HTMLElement>(
            '[data-testid="early-settlement-survey-scroll-thumb"]',
          );
          if (!cardWrapper || !questionCard || !scrollThumb) {
            return -1;
          }

          const transformMatch = scrollThumb.style.transform.match(
            /translateY\(([-\d.]+)px\)/,
          );
          const thumbOffset = transformMatch ? Number(transformMatch[1]) : 0;
          const cardMarginBottom = parseFloat(
            window.getComputedStyle(questionCard).marginBottom,
          );
          const maxThumbOffset =
            cardWrapper.clientHeight -
            scrollThumb.clientHeight -
            cardMarginBottom;

          return Math.round(thumbOffset - maxThumbOffset);
        }),
      )
      .toBe(0);

    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_NEXT).click();
    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_QUESTION_TITLE),
    ).toHaveText('短题目');
    await expect(scrollIndicator).toBeHidden();
    await expect
      .poll(() =>
        cardWrapper.evaluate((element) => Math.round(element.scrollTop)),
      )
      .toBe(0);

    await page
      .locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_OPTION)
      .first()
      .click();
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_NEXT).click();
    await expect(
      page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_QUESTION_TITLE),
    ).toHaveText(SCROLL_SURVEY_FETCH_RESPONSE.data.survey.questions[2].title);
    await expect(scrollIndicator).toBeVisible();
    await expect
      .poll(() =>
        cardWrapper.evaluate((element) => Math.round(element.scrollTop)),
      )
      .toBe(0);
    await expect
      .poll(() =>
        scrollThumb.evaluate(
          (element) => (element as HTMLElement).style.transform,
        ),
      )
      .toBe('translateY(0px)');
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清
   * 2. 选择问卷答案并提交
   * 3. 模拟问卷提交接口失败
   *
   * 验证点：
   * - 问卷提交失败不阻塞后续重新试算
   * - 重新试算成功后问卷弹窗关闭并继续原还款流程
   * - 问卷提交失败埋点被记录
   */
  test('问卷提交失败不阻塞后续流程', async ({ page }) => {
    await page.unroute(`**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SUBMIT}**`);
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SUBMIT}**`,
      (route) =>
        route.fulfill({
          status: 200,
          json: {
            success: false,
            code: '1002',
            message: '模拟问卷提交业务失败',
            data: {
              submitted: false,
              retryable: true,
            },
          },
        }),
    );

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH,
    );

    await bottomButton.click();
    await repayPreCheckResponsePromise;
    await surveyFetchResponsePromise;
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeVisible();

    await page
      .locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_OPTION)
      .first()
      .click();
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_NEXT).click();
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_OPTION).nth(1).click();

    const submitResponsePromise = page.waitForResponse(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SUBMIT}**`,
    );
    const retrialResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_CHECK_SUBMIT,
    );

    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_SUBMIT).click();

    const submitResponse = await submitResponsePromise;
    expect(submitResponse.status()).toBe(200);
    const retrialResponse = await retrialResponsePromise;
    expect(retrialResponse?.behaviorId).toBe('REQ-34783-flow-id');

    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();

    const submitFailEvent = findTrackEvent(
      await getTrackEvents(page),
      'settle_survey_submit_fail',
    );
    expectTrackEventNameOnly(submitFailEvent);
    expect(submitFailEvent).toMatchObject({
      surveyId: 'survey-REQ-34783',
      errorCode: '1002',
      errorMsg: '模拟问卷提交业务失败',
    });
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清
   * 2. 点击问卷跳过按钮
   *
   * 验证点：
   * - 跳过接口被调用
   * - 跳过后调用 repayCheckSubmit 继续流程
   * - 问卷弹窗关闭
   */
  test('跳过问卷后关闭弹窗', async ({ page }) => {
    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    await expect(bottomButton).toBeVisible();
    await expect(bottomButton).toHaveText('提前结清');

    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH,
    );
    const surveyFetchRequestPromise = page.waitForRequest(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
    );
    await bottomButton.click();

    await repayPreCheckResponsePromise;
    const surveyFetchRequest = await surveyFetchRequestPromise;
    const surveyFetchBody = surveyFetchRequest.postDataJSON();
    const surveyFetchResponse = await surveyFetchResponsePromise;
    expect(surveyFetchResponse?.data?.survey?.surveyId).toBe(
      'survey-REQ-34783',
    );

    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeVisible();

    const skipRequestPromise = page.waitForRequest(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SKIP}**`,
    );
    const repayCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_CHECK_SUBMIT,
    );
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_SKIP).click();

    const skipRequest = await skipRequestPromise;
    const skipBody = skipRequest.postDataJSON();
    expect(skipBody).toMatchObject({
      scene: 'SETTLEMENT',
      bizId: surveyFetchBody.bizId,
      surveyId: 'survey-REQ-34783',
    });
    expect(skipBody).not.toHaveProperty('flowId');
    expect(skipBody).not.toHaveProperty('currentQuestionId');
    const repayCheckResponse = await repayCheckResponsePromise;
    expect(repayCheckResponse?.behaviorId).toBe('REQ-34783-flow-id');

    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页并触发提前结清问卷
   * 2. 点击问卷跳过按钮
   * 3. 模拟跳过接口连续 3 次 HTTP 200 业务失败
   *
   * 验证点：
   * - 跳过接口总共静默尝试 3 次
   * - 跳过失败不展示用户提示
   * - 第 3 次跳过尝试完成后才发起重新试算
   * - 跳过失败不阻塞重新试算和后续流程
   * - 3 次失败后仅上报一次跳过失败埋点
   */
  test('跳过问卷失败时静默重试三次并继续流程', async ({ page }) => {
    const skipRequestBodies: Record<string, unknown>[] = [];
    const requestOrder: string[] = [];
    let collectRetrialOrder = false;
    let skipAttempt = 0;
    page.on('request', (request) => {
      if (
        collectRetrialOrder &&
        request.url().includes(API_PATHS.REPAY_CHECK_SUBMIT)
      ) {
        requestOrder.push('retrial-request');
      }
    });
    await page.unroute(`**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SKIP}**`);
    await page.route(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_SKIP}**`,
      async (route) => {
        skipAttempt += 1;
        const currentAttempt = skipAttempt;
        skipRequestBodies.push(route.request().postDataJSON());
        await route.fulfill({
          status: 200,
          json: {
            success: false,
            code: '1003',
            message: '模拟问卷跳过业务失败',
            data: {
              skipped: false,
            },
          },
        });
        requestOrder.push(`skip-response-${currentAttempt}`);
      },
    );

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const bottomButton = page
      .locator(SELECTORS.LOAN_DETAIL_BOTTOM_BUTTON)
      .first();
    const repayPreCheckResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_PRE_CHECK,
    );
    const surveyFetchResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH,
    );
    const surveyFetchRequestPromise = page.waitForRequest(
      `**/${API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH}**`,
    );

    await bottomButton.click();

    await repayPreCheckResponsePromise;
    const surveyFetchRequest = await surveyFetchRequestPromise;
    const surveyFetchBody = surveyFetchRequest.postDataJSON();
    await surveyFetchResponsePromise;
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeVisible();

    const retrialResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.REPAY_CHECK_SUBMIT,
    );

    collectRetrialOrder = true;
    await page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY_SKIP).click();

    const retrialResponse = await retrialResponsePromise;
    expect(retrialResponse?.behaviorId).toBe('REQ-34783-flow-id');
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();
    await expect(page.getByText('模拟问卷跳过业务失败')).toHaveCount(0);

    await expect
      .poll(() => skipRequestBodies.length, {
        timeout: 3000,
      })
      .toBe(3);
    await expect
      .poll(() => requestOrder, {
        timeout: 3000,
      })
      .toEqual([
        'skip-response-1',
        'skip-response-2',
        'skip-response-3',
        'retrial-request',
      ]);
    skipRequestBodies.forEach((skipBody) => {
      expect(skipBody).toMatchObject({
        scene: 'SETTLEMENT',
        bizId: surveyFetchBody.bizId,
        surveyId: 'survey-REQ-34783',
      });
    });

    const trackEvents = await getTrackEvents(page);
    const skipFailEvents = trackEvents.filter(
      (event) => event.eventName === 'settle_survey_skip_fail',
    );
    expect(skipFailEvents).toHaveLength(1);
    expectTrackEventNameOnly(skipFailEvents[0]);
    expect(skipFailEvents[0]).toMatchObject({
      surveyId: 'survey-REQ-34783',
      errorCode: '1003',
      errorMsg: '模拟问卷跳过业务失败',
    });
  });

  /**
   * 测试步骤：
   * 1. 进入借还详情页
   * 2. 点击中部还款栏位
   *
   * 验证点：
   * - 中部还款栏位可见
   * - 中部还款入口不触发提前结清预校验
   * - 中部还款入口不触发提前结清问卷获取
   * - 页面不展示问卷弹窗
   */
  test('中部还款入口不触发问卷流程', async ({ page }) => {
    let repayPreCheckCount = 0;
    let surveyFetchCount = 0;
    page.on('request', (request) => {
      if (request.url().includes(API_PATHS.REPAY_PRE_CHECK)) {
        repayPreCheckCount += 1;
      }
      if (request.url().includes(API_PATHS.EARLY_SETTLEMENT_SURVEY_FETCH)) {
        surveyFetchCount += 1;
      }
    });

    await page.goto(
      '/tradeRecord-loanDetail?orderNo=REQ-34783-order&uid=REQ-34783-user&mockScenario=scenario-REQ-34783',
    );

    const middleRepayButton = page
      .locator(SELECTORS.LOAN_DETAIL_MIDDLE_REPAY_BUTTON)
      .first();
    await expect(middleRepayButton).toBeVisible();
    await expect(middleRepayButton).toHaveText('去还款');

    const overdueInfoResponsePromise = waitForApiAndGetJson(
      page,
      API_PATHS.OVERDUE_INFO,
    );

    await middleRepayButton.click();
    await overdueInfoResponsePromise;

    await expect
      .poll(async () => surveyFetchCount, {
        timeout: 2000,
      })
      .toBe(0);
    expect(repayPreCheckCount).toBe(0);
    await expect(page.locator(SELECTORS.EARLY_SETTLEMENT_SURVEY)).toBeHidden();

    const trackEvents = await getTrackEvents(page);
    EXPECTED_SURVEY_EVENT_NAMES.forEach((eventName) => {
      expect(findTrackEvent(trackEvents, eventName)).toBeUndefined();
    });
  });
});
