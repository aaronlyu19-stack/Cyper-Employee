package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.resp.CustomerNoMappingResp;
import cn.caijiajia.customercenter.base.service.SwitchConfigService;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.bo.BatchSeqBo;
import cn.caijiajia.customercenter.customer.enums.CustomerNoPrefixEnum;
import cn.caijiajia.customercenter.customer.po.CustomerNoMapping;
import cn.caijiajia.customercenter.customer.repository.CustomerNoMappingRepo;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * 客户号相关服务
 *
 * @author 林选伟
 * @date 2024/5/2 11:02
 */
@Service
public class CustomerNoService {

    // 需要在序列号配置中心配置该KEY，参考：http://wiki.caijj.net/pages/viewpage.action?pageId=14981209
    @Value("${spring.application.name}")
    private String SEQUENCE_KEY;
    @Resource
    private SequenceClient sequenceClient;

    @Resource
    private PersonasFeignClient personasFeignClient;

    @Resource
    private CustomerNoMappingRepo customerNoMappingRepo;

    @Resource
    private SwitchConfigService switchConfigService;


    /**
     * 生成客户号
     * 平台唯一客户号，格式为客户类型-创建日期-自增序号-校验码，例P20240328000001000
     * 客户类型："P"为个人客户，“C”为企业客户
     * 创建日期：YYYYMMDD
     * 自增序号：该日的客户创建次序，格式为6位整数，XXXXXX
     *
     * @param uid          用户ID
     * @param customerType 客户类型
     * @return 客户号
     */
    public String generateCustomerNo(String uid, String customerType) {
        // 查询原数据客户号，如果不存在，则生成
        try {
            if (switchConfigService.customerNoCreateQuerySwitch()) {
                // 切换到查询客户中心保存数据
                CustomerNoMapping customerNoMapping = customerNoMappingRepo.getCustomerNoMappingByUid(uid);
                if (Objects.nonNull(customerNoMapping) && StringUtils.isNotBlank(customerNoMapping.getCustomerNo())) {
                    return customerNoMapping.getCustomerNo();
                }
            }
        } catch (Exception e) {
            LogUtil.warn("客户信息查询异常", "customerNoCreate", e, uid);
        }
        final int SEQ_SIZE = 6;
        String prefix = CustomerNoPrefixEnum.getCode(SEQUENCE_KEY);
        String customerNo;
        if (StringUtils.isBlank(prefix)) {
            customerNo = customerType + serialNo(SEQUENCE_KEY, SEQ_SIZE);
        } else {
            customerNo = prefix + customerType + serialNo(SEQUENCE_KEY, SEQ_SIZE);
        }
        // 保存客户号映射关系
        if (switchConfigService.customerNoSaveSwitch(uid)) {
            // 保存客户号信息
            saveCustomerNoMapping(customerNo, uid, new Date(), new Date());
        }
        return customerNo;
    }

    /**
     * 根据personas查询结果，保存客户号信息
     *
     * @param customerNo 客户号
     * @param uid        用户uid
     * @param createdAt  创建时间
     * @param updatedAt  修改时间
     */
    private void saveCustomerNoMapping(String customerNo, String uid, Date createdAt, Date updatedAt) {
        // 查询客户号信息是否已存在，如已存在，则不保存
        CustomerNoMapping mapping = customerNoMappingRepo.getCustomerNoMappingByCustomerNo(customerNo);
        if (Objects.isNull(mapping)) {
            CustomerNoMapping customerNoMapping = new CustomerNoMapping();
            customerNoMapping.setCustomerNo(customerNo);
            customerNoMapping.setUid(uid);
            customerNoMapping.setCreatedAt(createdAt);
            customerNoMapping.setUpdatedAt(updatedAt);
            customerNoMappingRepo.insert(customerNoMapping);
        }
    }


    /**
     * 生成序号
     *
     * @param seqKey 序列key
     * @param size   长度
     * @return 返回序号
     */
    private String serialNo(String seqKey, int size) {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(seqKey));
        final BatchSeqBo seqBo = sequenceBatchJsonObject.toJavaObject(BatchSeqBo.class);
        return seqBo.generateWithExpectedSize(size);
    }

    /**
     * 根据uid查询uid与客户号的映射关系
     *
     * @param uid 用户uid
     * @return uid与客户号映射
     */
    public CustomerNoMappingResp getCustomerNoMapping(String uid) {

        CustomerNoMapping customerNoMapping = customerNoMappingRepo.getCustomerNoMappingByUid(uid);
        return CustomerNoMappingResp.builder()
                .customerNo(customerNoMapping.getCustomerNo())
                .uid(customerNoMapping.getUid())
                .createdAt(customerNoMapping.getCreatedAt())
                .updatedAt(customerNoMapping.getUpdatedAt())
                .build();
    }


}
