package cn.caijiajia.payment.repository.manager.master;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.repository.dto.TBizCodeConfig;
import com.github.pagehelper.Page;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
public interface IBizCodeRepository {

    void save(BizCodeConfig bizCodeConfig);

    /**
     * 根据 bizCode、payChannel、bizType、生效状态 查询策略配置
     *
     * @param bizCode 策略码
     * @param payChannel 支付渠道
     * @param bizType 业务场景
     * @param enabled 是否生效
     * @return 匹配到唯一的策略配置
     */
    Optional<BizCodeConfig> getOne(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType, Boolean enabled);

    List<BizCodeConfig> queryBizCodeConfigList(QueryBizCodeConfigReq req);

    List<BizCodeConfig> queryBizCodeConfigListEnabledByBizCode(String bizCode);

    /**
     * 根据 bizCode 及 bizTypeEnum 查询策略码配置
     *
     * @param bizCode
     * @param bizTypeEnum
     * @return
     */
    List<TBizCodeConfig> listEnabled4BizCodeBizType(String bizCode, BizTypeEnum bizTypeEnum);

    List<TBizCodeConfig> listEnabled4BizType(String bizCode, BizTypeEnum bizTypeEnum);

    List<BizCodeConfig> queryBizCodeByCode(String bizCode, Boolean enable);

    void updateByBizCode(BizCodeConfig bizCodeConfig);

    Map<String, List<String>> queryBizCodeListByInput(QueryBizCodeConfigReq req);

    Integer queryBizCodeCnt(QueryBizCodeConfigReq req);

    List<BizCodeConfig> fetchMerchantIdInfoOverview(PayChannelEnum payChannel, List<BizTypeEnum> bizTypeList);

    List<BizCodeConfig> selectBizCodeConfigByBizCodeList(List<String> bizCodeList);

    Page<String> selectBizCode(String bizCode,String bizName,Integer pageNum,Integer pageSize,String sort,String order);

    void batchInsert(List<BizCodeConfig> bizCodeConfigList);

    void combinationBatchUpdateAddDelete(List<BizCodeConfig> addedBizCodeConfigList, List<BizCodeConfig> deletedBizCodeConfigList, List<BizCodeConfig> updatedBizCodeConfigList);


    BizCodeConfig selectBizCodeConfigById(Long id);
}
