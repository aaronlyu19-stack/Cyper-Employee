package cn.caijiajia.hbloandeal.common.bo;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.bo
 * @BelongsProject: hbloandeal-parent
 * @date 2024-02-27 10:33
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupportBankNameBo {

    private List<String> supportBankNames = Lists.newArrayList();

    private List<String> supportBankShortNames = Lists.newArrayList();

}
