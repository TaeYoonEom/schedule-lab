import {useState} from 'react';

export default function App() {
  const [schedules, setSchedules] = useState([
    { id: 1, title: '백엔드 면접', startDate: '2026-12-10', completed: false },
    { id: 2, title: '밴드 합주', startDate: '2026-12-12', completed: false },
    { id: 3, title: '영인이와 데이트', startDate: '2026-12-08', completed: true},
  ]);

  const [title, setTitle] = useState('');
  const [startDate, setStartDate] = useState('');

  function changeCompletion(id, completed) {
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