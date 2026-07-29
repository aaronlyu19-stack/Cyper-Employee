/**
 * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 提供的能力封装，避免直接依赖 `@/lib/adaptAPI`。
 */
declare module '@/lib/adaptAPI' {
  /**
   * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 对应能力。
   */
  export function updateNavigationBar(config: {
    navTitle?: string;
    rightBarItem?: Record<string, unknown>;
    backHandler?: () => void;
    [key: string]: unknown;
  }): void;

  /**
   * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 对应能力。
   */
  export function callbackToInvokeModule(): void;

  /**
   * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 对应能力。
   */
  export function reloadCurrentModule(): void;

  /**
   * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 对应能力。
   */
  export function login(callback?: () => void): void;

  /**
   * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 对应能力。
   */
  export function pageDidBecomeVisible(
    callback?: () => void,
    option?: {
      once?: boolean;
    },
  ): void;

  /**
   * @deprecated 已废弃。新代码请优先使用 `@shuhejs/shuheapi` 提供的能力封装。
   */
  const adaptAPI: {
    updateNavigationBar: typeof updateNavigationBar;
    callbackToInvokeModule: typeof callbackToInvokeModule;
    reloadCurrentModule: typeof reloadCurrentModule;
    login: typeof login;
    pageDidBecomeVisible: typeof pageDidBecomeVisible;
  };

  export default adaptAPI;
}
