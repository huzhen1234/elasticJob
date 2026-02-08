package com.hutu.elasticjob.job;

import org.apache.shardingsphere.elasticjob.api.ShardingContext;
import org.apache.shardingsphere.elasticjob.dataflow.job.DataflowJob;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * DataflowJob - 数据流作业
 * 分为抓取(fetchData)和处理(processData)两个步骤
 * streamingProcess: true    # ⚠️ 关键！true = 流式处理（持续拉取直到无数据）
 */
@Component
public class MyDataflowJob implements DataflowJob<Integer> {

    // 模拟一个“待处理队列”（实际中可能是数据库、MQ等）
    private static final List<Integer> PENDING_DATA = new CopyOnWriteArrayList<>();

    static {
        // 初始化一些测试数据
        for (int i = 1; i <= 50; i++) {
            PENDING_DATA.add(i);
        }
    }

    /**
     * 拉取待处理的数据（每个分片拉自己负责的部分）
     */
    @Override
    public List<Integer> fetchData(ShardingContext context) {
        int shard = context.getShardingItem();
        int totalShards = context.getShardingTotalCount();

        List<Integer> result = new ArrayList<>();
        // 简单按模分片：shard 0 处理偶数，shard 1 处理奇数（仅演示）
        for (Integer item : PENDING_DATA) {
            if (item % totalShards == shard) {
                result.add(item);
            }
        }
        System.out.println(">>> [DataflowJob] 分片 " + shard + " 拉取到数据: " + result);
        return result;
    }

    /**
     * 处理数据
     */
    @Override
    public void processData(ShardingContext context, List<Integer> data) {
        int shard = context.getShardingItem();
        System.out.println(">>> [DataflowJob] 分片 " + shard + " 开始处理: " + data);

        // 模拟处理耗时
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println(">>> [DataflowJob] 分片 " + shard + " 处理完成 ✅");
    }

}