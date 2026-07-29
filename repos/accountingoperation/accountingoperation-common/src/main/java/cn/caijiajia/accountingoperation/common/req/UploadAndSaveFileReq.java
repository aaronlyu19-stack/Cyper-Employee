package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.File;

/**
 * Date:2018/11/20
 * Time:下午1:45
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadAndSaveFileReq {
    @NotEmpty
    private String chargeUpId;

    private File file;

    @NotEmpty
    private String fileName;
}
