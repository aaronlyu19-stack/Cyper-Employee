package cn.caijiajia.fundcore.bo;

import cn.caijiajia.fundcore.bo.common.CommonResult;
import lombok.*;

import java.util.Objects;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDownLoadBo extends CommonResult {
    String bucketName;
    String filePath;
    String contractCode;
    String map;
    String bizSerial;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileDownLoadBo that = (FileDownLoadBo) o;
        return Objects.equals(contractCode, that.contractCode);
    }

    @Override
    public int hashCode() {

        return Objects.hash(contractCode);
    }
}
