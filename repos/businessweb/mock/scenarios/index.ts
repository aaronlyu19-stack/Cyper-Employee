import { getScenarioConfig } from './scenarios';
import type { MockResponse, ScenarioConfig } from './types';
import { ROUTE_MAP } from './types';

/**
 * 从请求中提取场景标识
 * 开发环境下会在接口请求的时候追加mockScenario参数
 */
export function extractScenario(req: any): string | null {
  const scenario = req.query?.mockScenario;
  return scenario || null;
}

/**
 * 获取场景化配置并执行
 * 仅支持函数形式的配置
 *
 * @param req - 请求对象
 * @param res - 响应对象
 * @param apiKey - 接口 key，与 ScenarioConfig['mocks'] 的 key 保持一致
 * @returns 是否匹配到场景配置
 *
 */
export async function getScenario(
  req: any,
  res: any,
  apiKey: keyof ScenarioConfig['mocks'],
): Promise<boolean> {
  const scenarioKey = extractScenario(req);

  // 如果没有找到场景标识,返回未匹配
  if (!scenarioKey) {
    return false;
  }

  // 根据场景标识获取对应的场景配置信息
  const scenario = getScenarioConfig(scenarioKey);

  // 如果场景配置不存在或者场景中没有配置该接口的 mock 数据
  if (!scenario || !scenario.mocks[apiKey]) {
    return false;
  }

  const mockHandler = scenario.mocks[apiKey];

  try {
    // 执行函数
    await mockHandler(req, res);
    console.info(
      `[场景Mock] 处理成功 - scenario: ${scenarioKey}, api: ${apiKey}`,
    );
    return true;
  } catch (error) {
    console.error(
      `[场景Mock] 处理失败 - scenario: ${scenarioKey}, api: ${apiKey}`,
      error,
    );
    return false;
  }
}

/**
 * 根据 ROUTE_MAP 自动生成场景化路由
 *
 * 每个路由的处理逻辑：
 * 1. 先尝试 URL 中 ?mockScenario=xxx 指定的场景
 * 2. 未匹配则 fallback 到 defaultMocks 中的默认处理函数
 *
 * @param defaultMocks - 各接口的默认处理函数（无场景时的兜底数据）
 * @returns express 路由对象，可直接 spread 到 export default
 *
 * @example
 * // hbloandeal.js
 * const scenarioRoutes = buildScenarioRoutes({
 *   overdueInfo: async (req, res) => { res.json(data); },
 * });
 * export default { ...manualRoutes, ...scenarioRoutes };
 */
export function buildScenarioRoutes(
  defaultMocks: Partial<Record<keyof ScenarioConfig['mocks'], MockResponse>>,
): Record<string, MockResponse> {
  const routes: Record<string, MockResponse> = {};

  for (const [apiKey, routePath] of Object.entries(ROUTE_MAP)) {
    const key = apiKey as keyof ScenarioConfig['mocks'];

    routes[routePath] = async (req: any, res: any) => {
      // 1. 尝试场景化配置
      const isScenario = await getScenario(req, res, key);
      if (isScenario) return;

      // 2. Fallback 到默认处理
      const defaultHandler = defaultMocks[key];
      if (defaultHandler) {
        await defaultHandler(req, res);
      }
    };
  }

  return routes;
}
