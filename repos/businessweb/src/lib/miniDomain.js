// creditweb 原来只有mini.huanbeiloan.net域名，但是在app中此域名是新增域名，且测试环境不校验域名，因此需要改造成随当前页面的域名，注意更新网关配置
// 不能使用huanbei:xxx链接，iframe不能识别
export const getDomainByRuntime = (env) => {
  if (env === 'local') {
    const origin = 'http://192.168.113.99:3000';
    return {
      origin,
      link: `${origin}/quick-lend`,
    };
  }

  const { origin } = window.location;

  return {
    origin,
    link: `${origin}/creditweb/quick-lend`,
  };
};
