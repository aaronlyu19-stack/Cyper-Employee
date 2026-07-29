import { expect, Page } from '@playwright/test';

/** 等待指定时间（毫秒），默认 2000ms */
export async function wait(ms: number = 2000): Promise<void> {
  await new Promise<void>((resolve) => {
    setTimeout(resolve, ms);
  });
}

/** 等待接口响应并返回 Response 对象 */
export async function waitForApiResponse(
  page: Page,
  urlPattern: string | RegExp,
  timeout = 10000,
) {
  return page.waitForResponse(
    (response) => {
      const url = response.url();
      if (typeof urlPattern === 'string') {
        return url.includes(urlPattern);
      }
      return urlPattern.test(url);
    },
    { timeout },
  );
}

/** 等待接口响应并返回 JSON 数据 */
export async function waitForApiAndGetJson<T = any>(
  page: Page,
  urlPattern: string | RegExp,
): Promise<T> {
  const response = await waitForApiResponse(page, urlPattern);
  return response.json() as Promise<T>;
}

/** 等待接口响应并验证状态码 */
export async function waitForApiAndVerifyStatus(
  page: Page,
  urlPattern: string | RegExp,
  expectedStatus = 200,
) {
  const response = await waitForApiResponse(page, urlPattern);
  expect(response.status()).toBe(expectedStatus);
  return response;
}

/** 等待元素可见并点击 */
export async function waitAndClick(
  page: Page,
  selector: string,
  timeout = 10000,
) {
  await page.waitForSelector(selector, { state: 'visible', timeout });
  await page.click(selector);
}

/** 等待元素可见并返回文本 */
export async function waitAndGetText(page: Page, selector: string) {
  await page.waitForSelector(selector, { state: 'visible' });
  return page.textContent(selector);
}

/** 等待弹窗出现 */
export async function waitForModal(page: Page, modalSelector = '.modal') {
  await page.waitForSelector(modalSelector, { state: 'visible' });
}

/** 等待 loading 消失 */
export async function waitForLoadingToDisappear(
  page: Page,
  loadingSelector = '.loading',
) {
  await page.waitForSelector(loadingSelector, { state: 'hidden' });
}

/** 滚动到元素位置 */
export async function scrollToElement(page: Page, selector: string) {
  await page.locator(selector).scrollIntoViewIfNeeded();
}

/** 等待页面稳定（无网络请求） */
export async function waitForPageStable(page: Page, timeout = 2000) {
  await page.waitForLoadState('networkidle', { timeout });
}
