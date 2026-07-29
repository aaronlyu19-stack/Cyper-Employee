package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanTagItem;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanTagEntity;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanTagPo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 借据标签相关映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanTagConvert {

    LoanTagConvert INSTANCE = Mappers.getMapper(LoanTagConvert.class);

    String LEFT_AMT = "leftAmt";
    /**
     * 借据标签领域对象转实体对象
     *
     * @param loanTag 借据标签领域对象
     * @return 借据标签实体对象
     */
    ClsLoanTagPo convertLoanTag(LoanTagDO loanTag);

    /**
     * 借据标签实体对象转领域对象
     *
     * @param clsLoanTagPo 借据标签实体对象
     * @return 借据标签领域对象
     */
    LoanTagDO convertLoanTagDomain(ClsLoanTagPo clsLoanTagPo);

    /**
     * 借据标签实体对象转领域对象-集合
     *
     * @param clsLoanTagPos 借据标签实体对象-集合
     * @return 借据标签领域对象-集合
     */
    List<LoanTagDO> convertLoanTagDomain(List<ClsLoanTagPo> clsLoanTagPos);

    /**
     * 借据标签分页对象转换
     * @param loanTagDos 原始分页对象
     * @return 转换后分页对象
     */
    PaginationResp<CustomerLoanTagItem> convertLoanTagPage(PaginationResp<LoanTagDO> loanTagDos);
    /**
     * loantag对象装换
     * @param loanTagDo 源对象
     * @return 目标对象
     */
    @Mapping(target = "writeOffTagAmt", expression = "java(refreshWriteOffTagAmt(loanTagDo))")
    CustomerLoanTagItem loanTagDOToCustomerLoanTagItem(LoanTagDO loanTagDo);

    /**
     * 核销金额
     * @param loanTagDo 对象
     * @return 核销金额
     */
    default Integer refreshWriteOffTagAmt(LoanTagDO loanTagDo){
        if(loanTagDo == null || StringUtils.isBlank(loanTagDo.getWriteOffTagContent())){
            return null;
        }
        JSONObject amtJosn = JSONObject.parseObject(loanTagDo.getWriteOffTagContent());
        if(amtJosn == null || !amtJosn.containsKey(LEFT_AMT)){
            return null;
        }
        return amtJosn.getInteger(LEFT_AMT);
    }

    /**
     * loantag对象装换
     * @param loanTagEntities 源对象
     * @return 目标对象
     */
    List<LoanTagDO> convertLoanTagDO(List<ClsLoanTagEntity> loanTagEntities);
}
