# COA24 - 计算机组成与结构 编程作业

南京大学计算机组成与结构课程编程作业，模拟完整计算机系统。

## 项目结构

```
COA24/
├── 01/  数据表示与转换
├── 02/  整数运算（ALU）
├── 03/  浮点运算（FPU）
├── 04/  高速缓存（Cache）
├── 05/  磁盘存储
├── 06/  虚拟存储与内存管理
└── 07/  CPU控制器
```

## 各模块功能

### 01 - 数据表示与转换
实现了 `Transformer` 类，完成以下数据格式转换：
- 整数真值 ↔ 32位补码二进制
- 十进制整数 ↔ NBCD码（8421码）
- 浮点数真值 ↔ 32位IEEE 754单精度格式
- 支持正负无穷、NaN等特殊值

### 02 - 整数运算单元 ALU
在 `ALU` 类中实现了32位补码整数运算：
- **add**: 补码加法
- **sub**: 补码减法
- **mul**: 布斯乘法（Booth's Algorithm），结果截取低32位
- **div**: 恢复/不恢复余数除法，除数为0时抛出 `ArithmeticException`

所有运算均通过模拟硬件方式实现，不得直接使用Java内置算术运算。

### 03 - 浮点运算单元 FPU
在 `FPU` 类中实现了IEEE 754浮点数运算：
- **add / sub**: 浮点加减法（含对阶、规格化、GRS保护位舍入）
- **mul**: 浮点乘法（阶码相加减偏置、尾数乘法）
- **div**: 浮点除法

边界处理包括：NaN、无穷、0、非规格化数、阶码上溢/下溢。

### 04 - 高速缓存 Cache
实现了基于策略模式的通用Cache系统：
- **映射策略**: 直接映射、关联映射、组关联映射
- **替换策略**: FIFO、LFU、LRU（实现 `ReplacementStrategy` 接口）
- **写策略**: 写直达（write-through）、写回（write-back）

配置：32KB总大小，64B行大小，512行。支持 `fetch`、`map`、`write` 方法。

### 05 - 磁盘存储与调度
在 `Disk` 类中实现了磁头寻道，在 `Scheduler` 类中实现了磁盘调度算法：
- **FCFS**: 先来先服务
- **SSTF**: 最短寻道时间优先
- **SCAN**: 扫描算法（电梯算法）
- **CSCAN**: 循环扫描算法
- **LOOK**: LOOK算法
- **CLOOK**: C-LOOK算法

磁盘参数：64MB，8磁头，256磁道/面，64扇区/道，512字节/扇区。

### 06 - 虚拟存储与内存管理单元 MMU
在 `MMU` 类中实现了三种地址转换模式：
- **实模式**: 物理地址 = 基址 << 4 + 偏移量
- **分段式**: 逻辑地址 → 线性地址（查GDT），含地址越界检测
- **段页式**: 分段后再分页（查页表），支持缺页中断

集成了 Cache 和 TLB（256行全相联、FIFO替换）。`Memory.timer = true` 可开启访问延时模拟。

### 07 - CPU控制器
在 `Controller` 类中实现了RISC-V指令周期：
- **取指 (fetch)**: PC → MAR → MBR → IR，PC递增
- **间址 (findOperand)**: 针对 `addc` 指令（opcode 1101110）的特殊间址寻址
- **执行 (operate)**: 执行 add、addi、lw、lui、jalr、ecall 指令
- **中断 (interrupt)**: ecall 触发中断，保存返回地址

使用2位ICC寄存器标记当前周期。寄存器GPR[0]=0，GPR[1]=返回地址ra。

## 公共工具类

| 类 | 功能 |
|---|---|
| `util/Transformer` | 字符串与二进制/十进制转换 |
| `util/DataType` | 32位数据封装（byte[4]存储） |
| `util/IEEE754Float` | IEEE 754常量与NaN正则表达式 |
| `util/BinaryIntegers` | 二进制位运算工具 |

## 构建与测试

每个模块为独立Maven项目：

```bash
cd 0X/
mvn compile        # 编译
mvn test           # 运行所有测试
mvn test -Dtest=ClassName           # 运行指定测试类
mvn test -Dtest=ClassName#methodName  # 运行指定测试方法
```

## 设计模式

- **策略模式**: Cache替换策略（FIFO/LFU/LRU）
- **单例模式**: Cache、Memory、Disk等硬件组件
