/**
 * 等待指定的毫秒数
 * @param ms 等待时长(毫秒)
 * @returns Promise 在指定时间后resolve
 */
export function wait(ms: number): Promise<void> {
  return new Promise((resolve) => {
    setTimeout(resolve, ms);
  });
}
