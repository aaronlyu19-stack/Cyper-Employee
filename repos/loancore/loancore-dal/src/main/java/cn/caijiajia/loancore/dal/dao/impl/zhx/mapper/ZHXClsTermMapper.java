package cn.caijiajia.loancore.dal.dao.impl.zhx.mapper;

import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ClsTermMapper
 *
 * @author zfl
 * @date 2025/3/16 14:28
 */
public interface ZHXClsTermMapper extends BizBaseMapper<ClsTermPo> {
    List<ClsTermPo> findTermPos(@Param("uid") String uid, @Param("repayFlag") Boolean rePayFlag, @Param("payOffFlag") Boolean payOffFlag,
                                 @Param("termIds") List<String> termIds);

    Long countTermPos(@Param("uid") String uid, @Param("repayFlag") Boolean rePayFlag, @Param("payOffFlag") Boolean payOffFlag,
                       @Param("termIds") List<String> termIds);
}
