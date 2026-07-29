package cn.caijiajia.payment.repository.typehandler;

import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * CBS变更类别枚举类型处理器
 *
 * @author CBS System
 * @date 2026-02-03
 */
@MappedTypes(CbsModifyTypeEnum.class)
public class CbsModifyTypeEnumTypeHandler extends BaseTypeHandler<CbsModifyTypeEnum> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, CbsModifyTypeEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    @Override
    public CbsModifyTypeEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String code = rs.getString(columnName);
        return CbsModifyTypeEnum.fromCode(code);
    }

    @Override
    public CbsModifyTypeEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String code = rs.getString(columnIndex);
        return CbsModifyTypeEnum.fromCode(code);
    }

    @Override
    public CbsModifyTypeEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String code = cs.getString(columnIndex);
        return CbsModifyTypeEnum.fromCode(code);
    }
}
