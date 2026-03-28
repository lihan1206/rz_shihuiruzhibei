package com.shihui.rz.config;

import com.shihui.rz.entity.AdditionLog;
import com.shihui.rz.entity.AdditionTask;
import com.shihui.rz.entity.PreparationLog;
import com.shihui.rz.entity.PreparationTask;
import com.shihui.rz.entity.RawMaterial;
import com.shihui.rz.entity.StorageTank;
import com.shihui.rz.entity.UserAccount;
import com.shihui.rz.enums.TaskStatus;
import com.shihui.rz.enums.TankStatus;
import com.shihui.rz.enums.UserRole;
import com.shihui.rz.repository.AdditionLogRepository;
import com.shihui.rz.repository.AdditionTaskRepository;
import com.shihui.rz.repository.PreparationLogRepository;
import com.shihui.rz.repository.PreparationTaskRepository;
import com.shihui.rz.repository.RawMaterialRepository;
import com.shihui.rz.repository.StorageTankRepository;
import com.shihui.rz.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class SeedBooter {

    private static final Logger log = LoggerFactory.getLogger(SeedBooter.class);

    @Bean
    CommandLineRunner initDemoData(UserAccountRepository userRepo,
                                   RawMaterialRepository materialRepo,
                                   PreparationTaskRepository prepTaskRepo,
                                   PreparationLogRepository prepLogRepo,
                                   StorageTankRepository tankRepo,
                                   AdditionTaskRepository addTaskRepo,
                                   AdditionLogRepository addLogRepo,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            UserAccount admin = userRepo.findByUsername("admin").orElseGet(() -> {
                UserAccount user = new UserAccount();
                user.setUsername("admin");
                user.setDisplayName("系统管理员");
                user.setRole(UserRole.ADMIN);
                user.setEnabled(true);
                user.setPasswordHash(passwordEncoder.encode("123456"));
                return userRepo.save(user);
            });

            UserAccount operator = userRepo.findByUsername("operator").orElseGet(() -> {
                UserAccount user = new UserAccount();
                user.setUsername("operator");
                user.setDisplayName("当班操作员");
                user.setRole(UserRole.OPERATOR);
                user.setEnabled(true);
                user.setPasswordHash(passwordEncoder.encode("123456"));
                return userRepo.save(user);
            });

            if (materialRepo.count() == 0) {
                RawMaterial m1 = new RawMaterial();
                m1.setBatchNo("SZ-202603-01");
                m1.setMaterialName("生石灰");
                m1.setQuantity(new BigDecimal("1200.00"));
                m1.setUnit("kg");
                m1.setStorageLocation("北仓一号位");
                m1.setOperator(admin);
                materialRepo.save(m1);

                RawMaterial m2 = new RawMaterial();
                m2.setBatchNo("SZ-202603-02");
                m2.setMaterialName("生石灰");
                m2.setQuantity(new BigDecimal("860.00"));
                m2.setUnit("kg");
                m2.setStorageLocation("南仓二号位");
                m2.setOperator(operator);
                materialRepo.save(m2);
            }

            if (prepTaskRepo.count() == 0) {
                PreparationTask task = new PreparationTask();
                task.setTaskName("一线中和池晨班制备");
                task.setTargetConcentration(new BigDecimal("95.00"));
                task.setTargetVolume(new BigDecimal("1500.00"));
                task.setExpectedStartTime(LocalDateTime.now().minusHours(6));
                task.setExpectedEndTime(LocalDateTime.now().minusHours(4));
                task.setStatus(TaskStatus.COMPLETED);
                task.setCreatedBy(admin);
                task = prepTaskRepo.save(task);

                PreparationLog logItem = new PreparationLog();
                logItem.setTask(task);
                logItem.setActualConcentration(new BigDecimal("94.30"));
                logItem.setActualVolume(new BigDecimal("1480.00"));
                logItem.setWaterAdded(new BigDecimal("820.00"));
                logItem.setMixingTime(28);
                logItem.setStartTime(LocalDateTime.now().minusHours(6));
                logItem.setEndTime(LocalDateTime.now().minusHours(5));
                logItem.setOperator(operator);
                logItem.setNotes("浆液稳定，适合直接投加");
                prepLogRepo.save(logItem);
            }

            if (tankRepo.count() == 0) {
                StorageTank t1 = new StorageTank();
                t1.setTankName("一号制浆罐");
                t1.setCurrentLevel(new BigDecimal("72.50"));
                t1.setTemperature(new BigDecimal("28.3"));
                t1.setStatus(TankStatus.NORMAL);
                t1.setLastUpdated(LocalDateTime.now().minusMinutes(15));
                tankRepo.save(t1);

                StorageTank t2 = new StorageTank();
                t2.setTankName("二号投加罐");
                t2.setCurrentLevel(new BigDecimal("91.00"));
                t2.setTemperature(new BigDecimal("30.1"));
                t2.setStatus(TankStatus.FULL);
                t2.setLastUpdated(LocalDateTime.now().minusMinutes(20));
                tankRepo.save(t2);
            }

            if (addTaskRepo.count() == 0) {
                AdditionTask addTask = new AdditionTask();
                addTask.setTargetPoint("废水池A");
                addTask.setTargetConcentration(new BigDecimal("88.00"));
                addTask.setTargetDose(new BigDecimal("620.00"));
                addTask.setExpectedTime(LocalDateTime.now().minusHours(2));
                addTask.setStatus(TaskStatus.COMPLETED);
                addTask.setCreatedBy(admin);
                addTask = addTaskRepo.save(addTask);

                AdditionLog addLog = new AdditionLog();
                addLog.setTask(addTask);
                addLog.setActualDose(new BigDecimal("600.00"));
                addLog.setActualConcentration(new BigDecimal("87.50"));
                addLog.setStartTime(LocalDateTime.now().minusHours(2));
                addLog.setEndTime(LocalDateTime.now().minusHours(1));
                addLog.setOperator(operator);
                addLog.setNotes("投加过程平稳，无堵塞");
                addLogRepo.save(addLog);
            }

            log.info("演示数据检查完成");
        };
    }
}
