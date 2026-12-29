import {useEffect, useState} from 'react';

export default function TodayRoutineList() {
    const [routines, setRoutines] = useState([]);

    useEffect(() => {
        async function loadRoutines() {
            try {
                const response = await fetch('/routines/today?page=0&size=20');

                if(!response.ok) {
                    throw new Error(`오늘의 루틴 조회 실패 (${response.status})`);
                }

                const data = await response.json();
                const allRoutines = [...data.content];

                for(let page = 1; page < data.totalPages; page++) {
                    const nextResponse = await fetch(`/routines/today?page=${page}&size=20`);

                    if(!nextResponse.ok) {
                        throw new Error(`루틴 목록 조회 실패 (${nextResponse.status})`);
                    }

                    const nextData = await nextResponse.json();
                    allRoutines.push(...nextData.content);
                }

                setRoutines(allRoutines);
            } catch (error) {
                console.log(error);
            }
        }

        loadRoutines();

    }, []);

    async function changeRoutineCompletion(id, completed) {
        try{
            const response = await fetch(`/routines/${id}/completion`, {
                method: 'PATCH',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify( {completed}),
            });

            if(!response.ok) {
                throw new Error(`루틴 완료 상태 변경 실패 (${response.status})`);
            }

            setRoutines((currentRoutines) =>
                currentRoutines.map((routine) =>
                    routine.id === id ? { ...routine, completed } : routine
                )
            );
        } catch (error) {
            console.log(error);
        }
    }

    const completedCount = routines.filter((routine) => routine.completed).length;


    return (
        <section className="routine-panel">
            <h2>오늘의 루틴 · 완료 {completedCount}/{routines.length}</h2>
            <ul>
                {routines.map((routine) => (
                    <li key={routine.id}>
                        <label>
                            <input type="checkbox" checked={routine.completed} onChange={(event) =>
                            changeRoutineCompletion(routine.id, event.currentTarget.checked)
                            } />
                            {routine.title}
                        </label>
                    </li>
                ))}
            </ul>
        </section>
    );
}