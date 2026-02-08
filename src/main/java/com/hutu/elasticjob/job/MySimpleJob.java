package com.hutu.elasticjob.job;

import org.apache.shardingsphere.elasticjob.api.ShardingContext;
import org.apache.shardingsphere.elasticjob.simple.job.SimpleJob;
import org.springframework.stereotype.Component;

/**
 * SimpleJob - 简单作业
 */
@Component
public class MySimpleJob implements SimpleJob {

    @Override
    public void execute(ShardingContext context) {
        int shard = context.getShardingItem();
        String param = context.getShardingParameter();

        System.out.println(">>> [MySimpleJob] 执行分片: " + shard + ", 参数: " + param + ", 时间: " + System.currentTimeMillis());
    }
}