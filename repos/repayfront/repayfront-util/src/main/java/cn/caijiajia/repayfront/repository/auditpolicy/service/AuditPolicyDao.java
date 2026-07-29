package cn.caijiajia.repayfront.repository.auditpolicy.service;

import cn.caijiajia.repayfront.mysql.domain.TAuditPolicy;
import cn.caijiajia.repayfront.mysql.domain.TAuditPolicyExample;
import cn.caijiajia.repayfront.mysql.mapper.TAuditPolicyMapper;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Repository
public class AuditPolicyDao {

    @Autowired
    private TAuditPolicyMapper mapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private ModelMapper modelMapper;

    public void insertOne(AuditPolicyArticlePo po) {
        validator.validate(po);

        TAuditPolicy tAuditPolicy = modelMapper.map(po, TAuditPolicy.class);

        tAuditPolicy.setPolicyConfig(JSON.toJSONString(po.getAuditPolicyForm()));
        tAuditPolicy.setExtend(new JSONObject().toJSONString());
        tAuditPolicy.setCreatedBy(po.getOperator());
        tAuditPolicy.setUpdatedBy(po.getOperator());
        tAuditPolicy.setUpdatedAt(null);
        tAuditPolicy.setPolicyName(StringUtils.left(tAuditPolicy.getPolicyName(), 120));
        mapper.insertSelective(tAuditPolicy);
    }

    /**
     * 不会更新如下内容：
     * auditPolicyForm「策略详细表单」
     */
    public int updateOneByPolicyCode(AuditPolicyArticlePo po) {
        Args.notBlank(po.getPolicyCode(), "policyCode");
        Args.notNull(po.getPolicyEdition(), "policyEdition");

        TAuditPolicyExample example = new TAuditPolicyExample();
        TAuditPolicyExample.Criteria criteria = example.createCriteria();
        criteria.andPolicyCodeEqualTo(po.getPolicyCode());

        TAuditPolicy tAuditPolicy = modelMapper.map(po, TAuditPolicy.class);

        tAuditPolicy.setUpdatedBy(po.getOperator());
        tAuditPolicy.setUpdatedAt(null);
        tAuditPolicy.setPolicyName(StringUtils.left(tAuditPolicy.getPolicyName(), 120));
        return mapper.updateByExampleSelective(tAuditPolicy, example);
    }

    public List<AuditPolicyArticlePo> select(List<AuditPolicyStatusCode> statusCodeList) {
        Args.notEmpty(statusCodeList, "statusCodeList");

        TAuditPolicyExample example = new TAuditPolicyExample();
        TAuditPolicyExample.Criteria criteria = example.createCriteria();
        criteria.andStatusIn(statusCodeList.stream().map(AuditPolicyStatusCode::name).collect(Collectors.toList()));

        List<TAuditPolicy> tAuditPolicyList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tAuditPolicyList)) {
            return Lists.newArrayList();
        }
        return tAuditPolicyList.stream().map(item -> {
                AuditPolicyArticlePo po = modelMapper.map(item, AuditPolicyArticlePo.class);
                po.setAuditPolicyForm(JSON.parseObject(item.getPolicyConfig(), AuditPolicyForm.class));
                po.setOperator(item.getUpdatedBy());
                return validator.requireVerified(po);
            }
        ).collect(Collectors.toList());
    }
}
