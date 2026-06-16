package ioc;

import ioc.annotiation.Component;
import ioc.annotiation.Inject;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DiContainer {
    private final Map<Class<?>, Object> instances = new HashMap<>();
    private final Map<String, Class<?>> classes = new HashMap<>();

    public void loadBean(Class<?> clazz) {
        if(!clazz.isAnnotationPresent(Component.class)) {
            throw new IllegalArgumentException("Класс"+ clazz.getSimpleName() + " должен содержать аннотацию @Component");
        }
        Component component = clazz.getAnnotation(Component.class);
        String name = component.value().isEmpty() ? clazz.getSimpleName() : component.value();
        classes.put(name, clazz);

    }

    public void loadBeans(Set<Class<?>> classes) {
        for(Class<?> clazz : classes) {
            loadBean(clazz);
        }
    }

    public <T> T initBean(Class<T> clazz) {
        if(instances.containsKey(clazz)) {
            return (T) instances.get(clazz);
        }

        Class<?> implClass = clazz;

        if(clazz.isInterface()) {
            for(Class<?> candidate : classes.values()) {
                if(clazz.isAssignableFrom(candidate)) {
                    implClass = candidate;
                    break;
                }
            }

            if(implClass == clazz) {
                throw new IllegalArgumentException(
                        "Не найдена реализация для интерфейса " + clazz.getSimpleName()
                );
            }

        }

        /*for(Class<?> c : classes.values()) {
            if(c.isAssignableFrom(clazz)) {
                implClass = c;
                break;
            }
        }

        if(implClass == null) {
            throw new IllegalArgumentException("Не удалось провести имплементацию для " + clazz.getSimpleName());
        }*/

        Object instance = createInstance(implClass);
        instances.put(clazz, instance);

        return (T) instance;


    }

    @SuppressWarnings("unchecked")
    private <T> T createInstance(Class<T> clazz) {
        try {
            Constructor<?> constructor = searchConstructor(clazz);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] parameters = new Object[parameterTypes.length];

            for(int i = 0; i < parameterTypes.length; i++) {
                parameters[i] = initBean(parameterTypes[i]);
            }

            return (T) constructor.newInstance(parameters);

        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    private Constructor<?> searchConstructor(Class<?> clazz) {
        Constructor<?> injectConstructor = null;
        Constructor<?> emptyConstructor = null;
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();

        for(Constructor<?> constructor : constructors) {
            if(constructor.isAnnotationPresent(Inject.class)) {
                injectConstructor = constructor;
            }
            if(constructor.getParameterCount() == 0) {
                emptyConstructor = constructor;
            }
        }

        if(injectConstructor != null) {
            injectConstructor.setAccessible(true);
            return injectConstructor;
        }

        if(emptyConstructor != null) {
            emptyConstructor.setAccessible(true);
            return emptyConstructor;
        }

        throw new RuntimeException("Нет подходящих конструкторов для " + clazz.getSimpleName());
    }

}
