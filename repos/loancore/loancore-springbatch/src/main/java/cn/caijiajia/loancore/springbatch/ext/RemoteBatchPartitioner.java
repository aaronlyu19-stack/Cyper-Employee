package cn.caijiajia.loancore.springbatch.ext;

import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;

import java.util.HashMap;
import java.util.Map;

public class RemoteBatchPartitioner implements Partitioner {
  @Override
  public Map<String, ExecutionContext> partition(int partitionerParam) {
    String str = String.valueOf(partitionerParam);
    int gridSize = Integer.parseInt(str.substring(str.length() - 2));
    int podSize = Integer.parseInt(str.substring(0, str.length() - 2));
    Map<String, ExecutionContext> map = new HashMap<>();
    for (int podIndex = 0; podIndex < podSize; podIndex++) {
      for (int gridIndex = 0; gridIndex < gridSize; gridIndex++) {
        ExecutionContext context = new ExecutionContext();
        context.putString(RemotePartitionUtil.POD, Integer.toString(podIndex));
        map.put(RemotePartitionUtil.partitionKey(podIndex, gridIndex), new ExecutionContext());
      }
    }
    return map;
  }
}
