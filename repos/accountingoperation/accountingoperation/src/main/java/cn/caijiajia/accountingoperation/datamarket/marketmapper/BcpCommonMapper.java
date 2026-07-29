package cn.caijiajia.accountingoperation.datamarket.marketmapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface BcpCommonMapper {
    List<Map<String, Object>> selectByCriteria(@Param("day") String day,
                                               @Param("table") String table);

    int countByCriteria(@Param("day") String day,
                        @Param("table") String table);

}