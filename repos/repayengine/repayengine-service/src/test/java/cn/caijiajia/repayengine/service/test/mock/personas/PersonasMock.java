package cn.caijiajia.repayengine.service.test.mock.personas;

import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;
import cn.caijiajia.repayengine.service.test.utils.UserUtil;
import com.google.common.collect.Lists;
import org.mockito.Mockito;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class PersonasMock {


    public static void stab(PersonasFeignClient personasFeignClient) {
        Mockito.when(personasFeignClient.getUserApplyInfo(Mockito.any())).thenAnswer(mock -> {
            UserApplyInfoReq req = mock.getArgument(0);
            TestUserInfo userInfo = UserUtil.getUserByUid(req.getUid());
            return Lists.newArrayList(UserApplyInfoResp.builder()
                    .uid(userInfo.getUid())
                    .name(userInfo.getName())
                    .identificationNo(userInfo.getIdNo())
                    .build());
        });
    }
}
