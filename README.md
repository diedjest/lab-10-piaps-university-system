# Лабораторная работа № 10. UML-моделирование

## Университетская информационная система

Консольная программа на Java показывает структуру ФКН ВГУ и сведения о сотрудниках. Через меню можно зарегистрировать сотрудника, указать часы его участия в проекте и назначить курс преподавателю. При запуске загружается небольшой набор демонстрационных данных. Изменения хранятся до выхода из программы.

Ссылка на репозиторий проекта https://github.com/diedjest/lab-10-piaps-university-system

## Запуск

Откройте проект в IntelliJ IDEA, и запустите `ConsoleApp.main()`. Команды вводятся в окне **Run**.

[Скриншот работы программы](screenshots/img.png)

## Диаграммы PlantUML

### Прецеденты

![Диаграмма прецедентов](uml/use-cases.svg)

### Проектная диаграмма классов

![Проектная диаграмма классов](uml/classes-design.svg)

### Итоговая диаграмма классов

![Итоговая диаграмма классов](uml/classes.svg)

### Диаграмма активностей UC03. Регистрация сотрудника

![Регистрация научного сотрудника](uml/uc03-activity.svg)

### Диаграмма последовательностей UC04. Учёт часов в проекте

![Указание часов участия в проекте](uml/uc04-sequence.svg)

[Исходники диаграмм (.puml)](uml/)

## Генерация кода и обратное проектирование

Скрипт на Python 3 генерирует каркас Java-классов из проектной диаграммы. Команда для PowerShell из папки с `pom.xml`:

```powershell
py -3 tools/forward_uml.py uml/classes-design.puml target/generated-uml
```

`ReverseUml.java` извлекает поля, методы и наследование из скомпилированных классов. Кратности связей берутся из проектной диаграммы.

```powershell
New-Item -ItemType Directory -Force target/classes | Out-Null
$javaFiles = Get-ChildItem src/main/java -Recurse -Filter *.java
javac -encoding UTF-8 -parameters -d target/classes $javaFiles.FullName
java -cp target/classes tools/ReverseUml.java target/classes uml/classes-design.puml uml/classes.puml
```
