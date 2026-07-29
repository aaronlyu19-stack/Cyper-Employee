package cn.caijiajia.customercenter.migration.job.datasyn;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 数据同步处理测试
 *
 * @author 付晓飞
 * @date 2024/6/24 6:36 下午
 */
@Component
public class DataSynHandleTest implements IDataSynHandle<DataSynHandleTest.SynData> {
    @Override
    public List<SynData> fetchData(Long minId, Long maxId) {
        return Collections.singletonList(new SynData("abc"));
    }

    @Override
    public boolean synData(SynData data) {
        System.out.println(data.getName());
        throw SkipSynException.of("");
    }

    @Getter
    public static class SynData implements ISynData {

        public SynData(String name) {
            this.name = name;
        }

        private final String name;

        @Override
        public Object getId() {
            return 1;
        }

        @Override
        public String getUid() {
            return name;
        }

    }
}
