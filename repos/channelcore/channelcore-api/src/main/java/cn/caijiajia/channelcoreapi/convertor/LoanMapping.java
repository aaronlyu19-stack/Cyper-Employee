package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.loan.CertificateSyncBO;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq.CertificateSyncTaskItem;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * Loan 相关业务对象映射
 * 使用 MapStruct 进行对象转换,支持凭证同步等场景
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/11/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {LocalDateTime.class, DateUtil.class},
        uses = CommonMapping.class)
public interface LoanMapping {

    /**
     * LoanMapping 单例实例
     */
    LoanMapping INSTANCE = Mappers.getMapper(LoanMapping.class);

    /**
     * 将凭证同步业务对象转换为凭证同步任务项
     * <p>
     * 字段映射关系:
     * <ul>
     *   <li>orderNo → billNO (订单号映射为账单号)</li>
     *   <li>其他字段自动映射</li>
     * </ul>
     * </p>
     *
     * @param certificateSyncBO 凭证同步业务对象
     * @return 凭证同步任务项
     */
    @Mapping(target = "billNo", source = "orderNo")
    CertificateSyncTaskItem convertCertificateSyncBO(CertificateSyncBO certificateSyncBO);

    /**
     * 批量将凭证同步业务对象转换为凭证同步任务项列表
     *
     * @param certificateSyncBOList 凭证同步业务对象列表
     * @return 凭证同步任务项列表
     */
    List<CertificateSyncTaskItem> convertCertificateSyncBOList(List<CertificateSyncBO> certificateSyncBOList);
}
