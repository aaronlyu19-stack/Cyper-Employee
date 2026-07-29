package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercfc.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 个人综合信息查询使用授权书-工商银行
 * Created by huangshimin on 2021-07-16.
 */
@Service
@ESignTemplateCode(value = "HAIERCFC.grzhxxcxsysqs")
public class HaiercfcGrzhxxcxsysqsBuilder extends HaiercfcBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userMobile",
                "userIdNo",
                "signDay"
        );
        return getCommonResources(lendTransBo, resourceNames);
    }
}
