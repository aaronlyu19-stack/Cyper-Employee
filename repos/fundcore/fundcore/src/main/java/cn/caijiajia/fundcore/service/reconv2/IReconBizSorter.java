package cn.caijiajia.fundcore.service.reconv2;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public interface IReconBizSorter {


    int orderBy();

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    enum Level {

        HIGH_LEVEL(1),
        MIDDLE_LEVEL(2),
        LOW_LEVEL(3),
        BASIC_LEVEL(99);

        private int level;
    }
}
