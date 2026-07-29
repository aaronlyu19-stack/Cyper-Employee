package cn.caijiajia.fundcore.bo.filetransform;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileReTransResultBo<T> {
    private Boolean execStatus;
    private String describe;
    private T result;
}
