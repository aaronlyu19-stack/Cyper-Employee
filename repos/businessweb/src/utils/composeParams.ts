import ShuheAPI from '@shuhejs/shuheapi';

export const composeParams = (): Record<string, any> => {
  const allParams = {
    ...ShuheAPI.allParams()?.sh_bizParams,
    ...ShuheAPI.allParams(),
  };
  return allParams;
};
