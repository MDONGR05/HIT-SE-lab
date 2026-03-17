# 软件工程实验 (Software Engineering Labs)

本项目包含软件工程课程的所有实验任务。

## 目录结构

- [Lab1/](./Lab1/): 基于大模型的编程与 Git 实战
    - `src/`: 源代码
    - `data/`: 实验语料
    - `docs/`: 实验手册与报告模板
- [Lab2/](./Lab2/): (待添加)
- [Lab3/](./Lab3/): (待添加)
- [Lab4/](./Lab4/): (待添加)

## 如何运行 (Lab 1)

1. 进入 `Lab1` 目录。
2. 编译源代码：
   ```bash
   javac -encoding UTF-8 -d bin src/*.java
   ```
3. 运行程序：
   ```bash
   java -Dfile.encoding=UTF-8 -cp bin Lab1 data/Easy\ Test.txt
   ```
