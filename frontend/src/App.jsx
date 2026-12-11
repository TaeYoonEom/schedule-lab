import {useEffect, useState} from 'react';

export default function App() {
  const [schedules, setSchedules] = useState([]);
  const [title, setTitle] = useState('');
  const [startDate, setStartDate] = useState('');

  useEffect(() => {
    async function loadSchedules() {
      try {
        const response = await fetch('/schedules');

        if (!response.ok) {
          throw new Error(`일정 조회 실패 (${response.status})`);
        }

        const data = await response.json();
        setSchedules(data.content);
      } catch (error) {
        console.error(error);
      }
    }

    loadSchedules();
  }, []);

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

  function addSchedule(event) {
    event.preventDefault();

    const trimmedTitle = title.trim();
    if (!trimmedTitle) return;

    const newSchedule = {
      id: crypto.randomUUID(),
      title: trimmedTitle,
      startDate,
      completed: false,
    };

    setSchedules((current) => [...current, newSchedule]);
    setTitle('');
  }

  return (
      <main>
        <h1>내 일정</h1>

        <form onSubmit={addSchedule}>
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

        <ul>
          {schedules.map((schedule) => (
              <li key={schedule.id}>
                <label>
                  <input
                      type="checkbox"
                      checked={schedule.completed}
                      onChange={(event) =>
                          changeCompletion(schedule.id, event.currentTarget.checked)
                      }
                  />
                  {schedule.title} · {schedule.startDate} · {schedule.completed ? '완료' : '미완료'}
                </label>
              </li>
          ))}
        </ul>
      </main>
  );
}