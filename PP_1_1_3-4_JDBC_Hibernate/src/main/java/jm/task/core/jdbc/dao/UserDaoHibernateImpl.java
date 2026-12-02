package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;

import java.util.List;

    //Для реализации через Hibernate
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

    //Для реализации методов createUsersTable и dropUsersTable
    //с помощью SQL по условиям задания 1.1.4
import java.sql.Statement;



public class UserDaoHibernateImpl implements UserDao {
    private final SessionFactory sessionFactory;

    public UserDaoHibernateImpl() {
        this.sessionFactory = Util.getSessionFactory();
    }


    @Override
    public void createUsersTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL, "
                + "lastName VARCHAR(255) NOT NULL, "
                + "age TINYINT"
                + ") ENGINE=InnoDB";
        executeSql(sql, "создания таблицы users");
    }

    @Override
    public void dropUsersTable() {
        executeSql(
                "DROP TABLE IF EXISTS users",
                "удаления таблицы users"
        );
    }

    private void executeSql(String sql, String operation) {
        try (Session session = sessionFactory.openSession()) {
            session.doWork(connection -> {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(sql);
                }
            });
        } catch (HibernateException e) {
            throw new RuntimeException("Ошибка выполнения операции - " + operation, e);
        }
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            session.persist(new User(name, lastName, age));

            transaction.commit();
        } catch (HibernateException e) {
            rollback(transaction);
            throw new RuntimeException(
                    "Ошибка сохранения пользователя", e
            );
        }
    }

    @Override
    public void removeUserById(long id) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            User user = session.get(User.class, id);

            if (user != null) {
                session.delete(user);
            }

            transaction.commit();
        } catch (HibernateException e) {
            rollback(transaction);
            throw new RuntimeException(
                    "Ошибка удаления пользователя с id = " + id, e
            );
        }
    }

    @Override
    public List<User> getAllUsers() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM User ORDER BY id",
                    User.class
            ).getResultList();
        } catch (HibernateException e) {
            throw new RuntimeException(
                    "Ошибка получения списка пользователей", e
            );
        }
    }

    @Override
    public void cleanUsersTable() {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            session.createQuery("DELETE FROM User").executeUpdate();

            transaction.commit();
        } catch (HibernateException e) {
            rollback(transaction);
            throw new RuntimeException(
                    "Ошибка очистки таблицы users", e
            );
        }
    }

    private void rollback(Transaction transaction) {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }
    }
}
