// 接口文档：http://wiki.caijj.net/pages/viewpage.action?pageId=277050759
import { mock } from 'mockjs';

export default {
  'POST /apimock/userauth/intention/result': (_req, res) => {
    res.json(
      mock({
        _mock: true,
        message: '@cword(5, 10)',

        // 核身成功时才有的字段
        otp: '@id',

        // 核实失败时才有的字段
        // code: 1,
      }),
    );
  },
};
