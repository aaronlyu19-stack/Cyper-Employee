package cn.caijiajia.channelcore.openapi.service.dxm.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jolokia.util.Base64Util;

import java.io.File;
import java.util.List;
import java.util.TreeSet;

import static cn.caijiajia.channelcore.openapi.service.dxm.file.DxmFileUtil.digest;

/**
 * 度小满文件上下文
 * @author wuxiaoxing
 * @date 2025/2/19 16:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DxmFileContext {
    private String key;
    private String salt;
    private String sign;
    private String cipherDir;
    private List<String> fileNames;
    private String sourceDir;
    private String digestAlgorithm;
    private String alg;

    /**
     * 构建验签内容
     * @return
     */
    public String buildSignText() {
        StringBuilder builder = new StringBuilder();
        if (!StringUtils.isBlank(this.alg)) {
            builder.append(this.alg);
        }

        builder.append(this.key);
        builder.append(this.salt);

        for (Object o : new TreeSet(this.fileNames)) {
            String fileName = (String) o;
            File file = new File(this.cipherDir, fileName);
            builder.append(Base64Util.encode(digest(this.digestAlgorithm, file)));
        }

        return builder.toString();
    }

}
