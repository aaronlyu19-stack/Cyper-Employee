package cn.caijiajia.loancore.dal.dao.impl.zhx.mapper;

import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundPo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ClsTermFundPo
 * @author zfl
 * @date 2025/3/16 15:04
 */
public interface ZHXClsTermFundMapper extends BizBaseMapper<ClsTermFundPo>{

    List<ClsTermFundPo> findTermFundPos(@Param("uid") String uid,@Param("repayFlag") Boolean rePayFlag,@Param("payOffFlag") Boolean payOffFlag,
                                        @Param("actualLabelList") List<String> actualLabelList,@Param("billNoList") List<String> billNoList);
    List<String> findTermId(@Param("uid") String uid,@Param("repayFlag") Boolean rePayFlag,@Param("payOffFlag") Boolean payOffFlag,
                                        @Param("actualLabelList") List<String> actualLabelList,@Param("billNoList") List<String> billNoList);


    Long countTermFundPos(@Param("uid") String uid,@Param("repayFlag") Boolean rePayFlag,@Param("payOffFlag") Boolean payOffFlag,
                          @Param("actualLabelList") List<String> actualLabelList,@Param("billNoList") List<String> billNoList);
}
