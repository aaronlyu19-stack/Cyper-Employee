package cn.caijiajia.channelcoreapi.util;

import java.util.Arrays;

import org.apache.commons.lang3.ArrayUtils;

import cn.hutool.core.util.ArrayUtil;

/**
 * 分片工具类
 * 
 * @author shaowei.duan
 * @date 2025-06-12
 */
public class ShardingUtil {

    /**
     * 分片数据
     * 
     * @param totalLines 总数
     * @param numChunks 分片数
     * @return 总:9 分片:8 [2,1,1,1,1,1,1,1]
     */
    public static int[] splitData(int totalLines, int numChunks) {
        int[] chunks = new int[numChunks];
        int baseSize = totalLines / numChunks;
        int remainder = totalLines % numChunks;
        // 填充baseSize数
        Arrays.fill(chunks, baseSize);
        for (int i = 0; i < remainder; i++) {
            chunks[i]++;
        }
        return chunks;
    }
    
    /**
     * 获取分片区间
     * 
     * @param totalLines 总数
     * @param numChunks 分片数
     * @param chunkIndex 分片数量从1开始
     * @return null 或者 当前分片区间
     *  总:9 分片:8 当前分片:1 [1,2]
     */
    public static int[] getChunkRange(int totalLines, int numChunks, int chunkIndex) {
        if (chunkIndex < 1 || chunkIndex > numChunks) {
            throw new IllegalArgumentException("分片索引必须在1到" + numChunks + "之间");
        }
        
        int[] chunks = splitData(totalLines, numChunks);
        int start = 1;
        
        // 计算前面所有分片的总行数
        for (int i = 0; i < chunkIndex - 1; i++) {
            start += chunks[i];
        }
        int end = start + chunks[chunkIndex - 1] - 1;
        // 当
        if (start > end) {
            return null;
        }
        return new int[]{start, end};
    }
}
