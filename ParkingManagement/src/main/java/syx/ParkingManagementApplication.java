package syx;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 停车场管理系统启动类
 * 
 * @author syx
 */
@SpringBootApplication
@MapperScan({"syx.common.login.mapper", "syx.user.mapper", "syx.admin.mapper"})
public class ParkingManagementApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ParkingManagementApplication.class, args);
    }
    
}
