import { useEffect, useState } from 'react';
import TodayRoutineList from './components/TodayRoutineList.jsx';
import './App.css';

export default function App() {
  const [schedules, setSchedules] = useState([]);
  const [title, setTitle] = useState('');
  const [startDate, setStartDate] = useState('');
  const [type, setType] = useState('');
  const [company, setCompany] = useState('');
  const [filterType, setFilterType] = useState('');
  const [filterFrom, setFilterFrom] = useState('');
  const [filterTo, setFilterTo] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [sortDirection, setSortDirection] = useState('asc');
  const [hasLoadedSchedules, setHasLoadedSchedules] = useState(false);

  useEffect(() => {
    async function loadSchedules() {
      try {
        const params = new URLSearchParams();

        if(filterType) {
          params.set('type', filterType);
        }

        if(filterFrom) {
          params.set('from', filterFrom);
        }

        if(filterTo) {
          params.set('to', filterTo);
        }
        params.set('page', String(page));
        params.set('size', '10');
        params.set('sort', `startDate,${sortDirection}`);

        const query = params.toString();
        const response = await fetch(query ? `/schedules?${query}` : '/schedules');

        if (!response.ok) {
          throw new Error(`일정 조회 실패 (${response.status})`);
        }

        const data = await response.json();
        setSchedules(data.content);
        setTotalPages(data.totalPages);
        setHasLoadedSchedules(true);
      } catch (error) {
        console.error(error);
      }
    }

    loadSchedules();
  }, [filterType, filterFrom, filterTo, page, sortDirection]);

  async function changeCompletion(id, completed) {
    const response = await fetch(`/schedules/${id}/completion`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ completed}),
    });

    if (!response.ok) {
      console.error(`완료 상태 변경 실패 (${response.status})`);
      return;
    }
    setSchedules((currentSchedules) =>
      currentSchedules.map((schedule) =>
        schedule.id === id? {...schedule, completed } : schedule
      )
    );
  }

  async function addSchedule(event) {
    event.preventDefault();

    const trimmedTitle = title.trim();
    if (!trimmedTitle) return;

    const newSchedule = {
      type,
      title: trimmedTitle,
      startDate,
      companyName: type === 'INTERVIEW' ? company.trim() : null,
    };

    const response = await fetch(`/schedules`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(newSchedule),
    });

    if (!response.ok) {
      console.error(`일정 등록 실패 (${response.status})`);
      return;
    }

    const { id } = await response.json();

    setSchedules((current) => [
      ...current,
      { ...newSchedule, id, completed: false },
    ]);
    setTitle('');
  }

  async function deleteSchedule(id) {
    const response = await fetch(`/schedules/${id}`, {
      method: 'DELETE'
    });

    if(!response.ok) {
      console.error(`일정 삭제 실패 (${response.status})`);
      return;
    }

    setSchedules((currentSchedules) =>
    currentSchedules.filter((schedule) => schedule.id !== id)
    );
  }

  return (
      <main>
        <h1>내 일정 관리</h1>

        <div className="dashboard">
          <section className="schedule-panel">


        <form className="schedule-form" onSubmit={addSchedule}>
          <label>
            일정 유형
            <select
                value={type}
                onChange={(event) => setType(event.currentTarget.value)}
                required
              >
              <option value="">일정 유형을 선택하세요</option>
              <option value="INTERVIEW">면접</option>
              <option value="PERSONAL_PLAN">개인 일정</option>
            </select>
          </label>
          {type === 'INTERVIEW' && (
              <label>
                회사명
                <input
                    value={company}
                    onChange={(event) => setCompany(event.currentTarget.value)}
                    required
                />
              </label>
          )}
          <label>
            시작 날짜
            <input
                type="date"
                value={startDate}
                onChange={(event) => setStartDate(event.currentTarget.value)}
                required
            />
          </label>
          <label>
            일정 제목
            <input
              value={title}
              onChange={(event) =>
                  setTitle(event.currentTarget.value)}
              />
          </label>
          <button type="submit">등록</button>
        </form>

        <div className="schedule-filters">
        <select
          value={filterType}
          onChange={(event) => {
            setFilterType(event.currentTarget.value);
            setPage(0);
          }}
          >
          <option value="">전체</option>
          <option value="INTERVIEW">면접</option>
          <option value="PERSONAL_PLAN">개인 일정</option>
        </select>

        <label>
          조회 시작일
          <input
            type="date"
            value={filterFrom}
            onChange={(event) => {
              setFilterFrom(event.currentTarget.value);
              setPage(0);
            }}
            />
        </label>
        <label>
          조회 종료일
          <input
              type="date"
              value={filterTo}
              onChange={(event) => {
                setFilterTo(event.currentTarget.value);
                setPage(0);
              }}
          />
        </label>
        <label>
          정렬
          <select
             value={sortDirection}
             onChange={(event) => {
               setSortDirection(event.currentTarget.value);
               setPage(0);
             }}
             >
            <option value="asc">날짜 빠른 순</option>
            <option value="desc">날짜 늦은 순</option>
          </select>
        </label>
        </div>
        {hasLoadedSchedules && schedules.length === 0 && (
            <p className="schedule-empty">조건에 맞는 일정이 존재하지 않습니다.</p>
        )}

        <ul className="schedule-list">
          {schedules.map((schedule) => (
              <li
                  key={schedule.id}
                  className={schedule.completed ? 'schedule-row schedule-row--completed' : 'schedule-row'}
              >
                <label>
                  <input
                      type="checkbox"
                      checked={schedule.completed}
                      onChange={(event) =>
                          changeCompletion(schedule.id, event.currentTarget.checked)
                      }
                  />
                  {schedule.title}

                </label>
                <span className="schedule-date">{schedule.startDate}</span>
                <span className="schedule-status">
                  {schedule.completed ? '완료' : '미완료'}
                </span>
                <button type="button" onClick={() => deleteSchedule(schedule.id)}>
                  삭제
                </button>
              </li>

          ))}
        </ul>
        <button
            type="button"
            disabled={page === 0}
            onClick={() => setPage((current) => current - 1)}
        >
          이전
        </button>
        <button
            type="button"
            disabled={page + 1 >= totalPages}
            onClick={() => setPage((current) => current + 1)}
        >
          다음
        </button>
          </section>

          <TodayRoutineList />
        </div>
      </main>
  );
}