package com.honeytoolbox.service.impl;

import com.honeytoolbox.mp.mapper.JobMapper;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 验证任务查询服务将调用方的数量限制收敛到安全范围后再访问 Mapper。 */
@ExtendWith(MockitoExtension.class)
class JobQueryServiceImplTest {
    @Mock
    private JobMapper jobMapper;

    /** 正常 limit 应原样用于 Mapper 查询并返回查询结果。 */
    @Test
    void recent_validLimit() {
        when(jobMapper.findRecent(10)).thenReturn(List.of());
        JobQueryServiceImpl service = new JobQueryServiceImpl(jobMapper);

        assertThat(service.recent(10)).isEmpty();

        verify(jobMapper).findRecent(10);
    }

    /** 小于允许范围的 limit 在服务层也会被修正为最小值。 */
    @Test
    void recent_clampsBelowMinimum() {
        when(jobMapper.findRecent(1)).thenReturn(List.of());
        JobQueryServiceImpl service = new JobQueryServiceImpl(jobMapper);

        service.recent(0);

        verify(jobMapper).findRecent(1);
    }

    /** 超过允许范围的 limit 在访问数据库前会被限制到最大值。 */
    @Test
    void recent_clampsAboveMaximum() {
        when(jobMapper.findRecent(50)).thenReturn(List.of());
        JobQueryServiceImpl service = new JobQueryServiceImpl(jobMapper);

        service.recent(100);

        verify(jobMapper).findRecent(50);
    }
}
