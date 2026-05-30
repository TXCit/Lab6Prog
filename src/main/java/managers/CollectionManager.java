package managers;

import io.OutputManager;
import models.Car;
import models.HumanBeing;
import models.WeaponType;
import util.HumanBeingValidator;
import util.IdGenerator;
import util.ValidationException;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * Управляет основной коллекцией объектов {@link models.HumanBeing}.
 * <p>
 * Отвечает за загрузку и сохранение коллекции, а также за операции поиска,
 * обновления, удаления и вычисления агрегатов.
 */
public final class CollectionManager {
    private final HashSet<HumanBeing> collection = new HashSet<>();
    private final ZonedDateTime initializationDate = ZonedDateTime.now();
    private final FileManager fileManager;
    private final OutputManager out;

    /**
     * Создаёт менеджер коллекции.
     *
     * @param fileManager менеджер чтения и записи коллекции в файл
     * @param out менеджер вывода служебных сообщений
     */
    public CollectionManager(FileManager fileManager, OutputManager out) {
        this.fileManager = fileManager;
        this.out = out;
    }

    /**
     * Загружает коллекцию из файла.
     * <p>
     * Некорректные элементы и элементы с дублирующимися идентификаторами
     * пропускаются. После загрузки генератор идентификаторов синхронизируется с
     * содержимым коллекции.
     */
    public void load() {
        try {
            List<HumanBeing> raw = fileManager.read();

            HashSet<HumanBeing> ok = new HashSet<>();
            Set<Integer> ids = new HashSet<>();

            int bad = 0;
            int duplicates = 0;

            for (HumanBeing h : raw) {
                try {
                    HumanBeingValidator.validate(h);
                    if (!ids.add(h.getId())) {
                        duplicates++;
                        continue;
                    }
                    ok.add(h);
                } catch (ValidationException e) {
                    bad++;
                } catch (Exception e) {
                    bad++;
                }
            }

            collection.clear();
            collection.addAll(ok);

            IdGenerator.syncWith(collection);

            out.println("Загружено элементов: " + collection.size());
            if (bad > 0) out.errorln("Пропущено некорректных элементов: " + bad);
            if (duplicates > 0) out.errorln("Пропущено элементов с повторяющимся id: " + duplicates);
        } catch (IOException e) {
            out.errorln("Не удалось прочитать файл: " + e.getMessage());
            out.errorln("Коллекция будет инициализирована пустой.");
            collection.clear();
            IdGenerator.syncWith(collection);
        } catch (Exception e) {
            out.errorln("Непредвиденная ошибка при загрузке: " + e.getMessage());
            out.errorln("Коллекция будет инициализирована пустой.");
            collection.clear();
            IdGenerator.syncWith(collection);
        }
    }

    /**
     * Сохраняет текущее состояние коллекции в файл.
     */
    public void save() {
        try {
            fileManager.write(collection);
        } catch (IOException e) {
            out.errorln("Ошибка сохранения: " + e.getMessage());
        }
    }

    /**
     * Возвращает дату и время создания менеджера коллекции.
     *
     * @return момент инициализации коллекции
     */
    public ZonedDateTime getInitializationDate() {
        return initializationDate;
    }

    /**
     * Возвращает полное имя класса, реализующего внутреннюю коллекцию.
     *
     * @return имя класса коллекции
     */
    public String getCollectionType() {
        return collection.getClass().getName();
    }

    /**
     * Возвращает количество элементов в коллекции.
     *
     * @return размер коллекции
     */
    public int size() {
        return collection.size();
    }

    /**
     * Возвращает неизменяемое представление всех элементов коллекции.
     *
     * @return коллекция элементов только для чтения
     */
    public Collection<HumanBeing> getAll() {
        return Collections.unmodifiableList(sortedAscending());
    }

    /**
     * Добавляет элемент в коллекцию.
     *
     * @param h добавляемый элемент
     * @return {@code true}, если элемент был добавлен, иначе {@code false}
     */
    public boolean add(HumanBeing h) {
        return collection.add(h);
    }

    /**
     * Ищет элемент по идентификатору.
     *
     * @param id идентификатор искомого элемента
     * @return найденный элемент или пустой результат, если совпадений нет
     */
    public Optional<HumanBeing> findById(int id) {
        return collection.stream()
                .filter(h -> h.getId() != null && h.getId().equals(id))
                .findFirst();
    }

    /**
     * Удаляет элемент по идентификатору.
     *
     * @param id идентификатор удаляемого элемента
     * @return {@code true}, если элемент был найден и удалён
     */
    public boolean removeById(int id) {
        return collection.removeIf(h -> h.getId() != null && h.getId().equals(id));
    }

    /**
     * Удаляет все элементы из коллекции.
     */
    public void clear() {
        collection.clear();
    }

    /**
     * Возвращает минимальный элемент коллекции согласно {@link HumanBeing#compareTo(HumanBeing)}.
     *
     * @return минимальный элемент или пустой результат для пустой коллекции
     */
    public Optional<HumanBeing> min() {
        return collection.stream().min(Comparator.naturalOrder());
    }

    /**
     * Удаляет все элементы, которые меньше указанного опорного элемента.
     *
     * @param pivot элемент для сравнения
     * @return количество удалённых элементов
     */
    public int removeLowerThan(HumanBeing pivot) {
        List<HumanBeing> toRemove = collection.stream()
                .filter(h -> h.compareTo(pivot) < 0)
                .toList();
        collection.removeAll(toRemove);
        return toRemove.size();
    }

    /**
     * Подсчитывает элементы, у которых значение weaponType меньше заданного.
     *
     * @param weaponType граничное значение weaponType
     * @return количество подходящих элементов
     */
    public long countLessThanWeaponType(WeaponType weaponType) {
        return collection.stream()
                .filter(h -> h.getWeaponType() != null && h.getWeaponType().compareTo(weaponType) < 0)
                .count();
    }

    /**
     * Возвращает элементы коллекции, отсортированные по возрастанию.
     *
     * @return новый список элементов в отсортированном порядке
     */
    public List<HumanBeing> sortedAscending() {
        return collection.stream()
                .sorted()
                .toList();
    }

    /**
     * Возвращает значения поля {@code car} всех элементов в порядке убывания.
     *
     * @return новый список автомобилей, отсортированный по убыванию
     */
    public List<Car> carsSortedDescending() {
        return collection.stream()
                .map(HumanBeing::getCar)
                .sorted(Comparator.nullsLast(Comparator.reverseOrder()))
                .toList();
    }

    /**
     * Заменяет элемент с указанным идентификатором на новое значение.
     *
     * @param id идентификатор обновляемого элемента
     * @param newValue новое значение элемента
     * @return {@code true}, если обновление выполнено успешно
     */
    public boolean updateById(int id, HumanBeing newValue) {
        Optional<HumanBeing> existing = findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        collection.remove(existing.get());
        collection.add(newValue);
        return true;
    }
}
