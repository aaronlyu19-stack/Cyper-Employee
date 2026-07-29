package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.bo.cert
 * @BelongsProject: fundcore
 * @Description：代偿&放款凭证处理器支持bank bo
 * @date 3/23/23 9:10 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CertHandlerBanksBo {

    /**
     * 通用处理bank
     */
    private List<String> commonHandler;

    /**
     * 特殊处理bank
     */
    private List<String> fileGwToS3Handler;

    /**
     * 以资方文件夹文件为左，反查表数据
     */
    private List<String> fileToS3Handler;


}
