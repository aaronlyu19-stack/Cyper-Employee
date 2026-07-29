package cn.caijiajia.customercenter.migration.compareservice;

import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoModifyMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfoModify;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 进件数据变更对比服务
 *
 * @author 付晓飞
 * @date 2024/8/29 下午5:05
 */
@Component
public class UserApplyInfoModifyCompareService {

    @Resource
    private UserApplyInfoModifyMapper userApplyInfoModifyMapper;

    public UserApplyInfoChangeLogResp.UserApplyChangeLog getUserApplyInfoChangeLog(UserApplyInfoModify data) {

        return UserApplyInfoChangeLogResp.UserApplyChangeLog.builder()
                .preContent(JSONObject.parseObject(data.getLastInfo()))
                .afterContent(JSONObject.parseObject(data.getCurrentInfo()))
                .updatedAt(data.getUpdatedAt())
                .build();


    }

}
