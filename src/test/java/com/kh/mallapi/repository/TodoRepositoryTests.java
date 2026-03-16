package com.kh.mallapi.repository;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.log;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.kh.mallapi.domain.Todo;

import lombok.extern.log4j.Log4j2;

@SpringBootTest
@Log4j2
public class TodoRepositoryTests {
	@Autowired
	private TodoRepository todoRepository;

	// @Test
	public void test1() {
		log.info("================");
		log.info("todoRepository");
		log.info("================");
	}

	// MyBatis insert == repository.save(Entity)
	// @Test
	public void testInsert() {
		for (int i = 1; i <= 100; i++) {
			Todo todo = Todo.builder().title("Title..." + i).dueDate(LocalDate.of(2023, 12, 31)).writer("user00")
					.build();
			// Todo todo1 = new Todo();
			// Todo todo2 = new Todo(null, null, null, false, null);
			// jpa : save(Entity)
			// insert into todo tbl_todo values(todo_seq.nextval(), 'title...1', false,
			// 'user00', '2026-03-09'))
			todoRepository.save(todo); // MyBatis insert쿼리문과 같다
		}
	}

	// MyBatis select * from tbl_todo where tno=33 == repository.findById(33L)
	// @Test
	public void testRead() {
		// 존재하는 번호로 확인
		Long tno = 33L;
		java.util.Optional<Todo> result = todoRepository.findById(tno);
		// 에러가 발생하면 NoSuchElementException
		Todo todo = result.orElseThrow();
		log.info(todo);
	}

	// MyBatis update
	// API => 1. repository.findById(33L) 2. 해당컬럼 setter 3. repository.save(Entity)
	// @Test
	public void testModify() {
		Long tno = 33L;
		java.util.Optional<Todo> result = todoRepository.findById(tno);
		Todo todo = result.orElseThrow();
		// 수정할 항목만 setter로 수정(수정불가 항목은 여기서 방어)
		todo.changeTitle("Modified 33...");
		todo.changeComplete(true);
		todo.changeDueDate(LocalDate.of(2023, 10, 10));
		todoRepository.save(todo);
	}

	// MyBatis delete from tbl_todo where tno = 1
	// == repository.deleteById(1L)
	// @Test
	public void testDelete() {
		Long tno = 1L;
		todoRepository.deleteById(tno);
	}
	//페이징기법 : todoRepository.findAll(pageable);
	//Pageable pageable = PageRequest.of(0(시작페이지), 10(페이지당 데이터 레코드수), Sort.by("tno"(정렬기준)).descending());
	@Test
	public void testPaging() {
		// 0번째 페이지요청(페이지 인덱스는 0부터 시작), 한 페이지에 10개의 레코드,
		// 정렬기준은 tno 필드를 기준으로 내림차순
		Pageable pageable = PageRequest.of(1, 5, Sort.by("tno").descending());
		// Page<Todo>타입 반환되며, 전체 정보(총 개수, 현재 페이지 등)가 포함
		// => List<Todo> : 1페이지에 해당되는 10레코드수가 들어있다
		Page<Todo> result = todoRepository.findAll(pageable);
		// 전체 데이터 개수(전체 Todo 엔티티 수)를 로그로 출력
		log.info(result.getTotalElements());
		// 현재 페이지(0페이지)에 포함된 Todo 목록을 가져온다.
		result.getContent().stream().forEach(todo -> log.info(todo));
	}

}
