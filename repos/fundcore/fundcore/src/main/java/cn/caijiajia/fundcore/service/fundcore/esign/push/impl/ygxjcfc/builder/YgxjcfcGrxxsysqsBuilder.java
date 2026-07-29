package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ygxjcfc.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 阳光消金个人信息使用授权书
 * Created by huangshimin on 2021-05-13.
 */
@Slf4j
@Service
@ESignTemplateCode(value = "YGXJCFC.grxxsysqs")
public class YgxjcfcGrxxsysqsBuilder extends YgxjcfcBaseBuilder {

    @Autowired
    private CreditInfoService creditInfoService;


    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);

        CreditInfo info = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

        // 授信审批申请件编号
        resources.put("contractNoNew", info.getRsv1());
        return resources;
    }
}
