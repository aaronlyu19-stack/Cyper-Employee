package cn.caijiajia.payment.repository.typehandler;

import cn.caijiajia.payment.common.enums.CbsStatusEnum;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * CBS状态枚举类型处理器
 *
 * @author CBS System
 * @date 2026-02-03
 */
@MappedTypes(CbsStatusEnum.class)
public class CbsStatusEnumTypeHandler extends BaseTypeHandler<CbsStatusEnum> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, CbsStatusEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    @Override
    public CbsStatusEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String code = rs.getString(columnName);
        return CbsStatusEnum.fromCode(code);
    }

    @Override
    public CbsStatusEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String code = rs.getString(columnIndex);
        return CbsStatusEnum.fromCode(code);
    }

    @Override
    public CbsStatusEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String code = cs.getString(columnIndex);
        return CbsStatusEnum.fromCode(code);
    }
}
