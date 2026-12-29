import {useCallback, useEffect, useState} from 'react';

export default function TodayRoutineList() {
    const [routines, setRoutines] = useState([]);
    const [showManager, setShowManager] = useState(false);
    const [routineTitle, setRoutineTitle] = useState('');
    const [showPeriod, setShowPeriod] = useState(false);
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [managedRoutines, setManagedRoutines] = useState([]);

    const loadRoutines = useCallback(async () => {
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
    }, [])

    const loadManagedRoutines = useCallback(async () => {
        try {
            const size = 20;
            const response = await fetch(`/routines?page=0&size=${size}&sort=id,asc`);

            if(!response.ok) {
                throw new Error(`루틴 조회 실패 (${response.status})`);
            }

            const data = await response.json();
            const allRoutines = [...data.content];

            for (let page = 1; page < data.totalPages; page++) {
                const nextResponse = await fetch(`/routines?page=${page}&size=${size}&sort=id,asc`);

                if(!nextResponse.ok) {
                    throw new Error(`루틴 관리 목록 조회 실패 (${response.status})`);
                }

                const nextData = await nextResponse.json();
                allRoutines.push(...nextData.content);
            }

            setManagedRoutines(allRoutines);

        } catch (error) {
            console.log(error);
        }

    }, []);

    useEffect(() => {
        loadRoutines();

    }, [loadRoutines]);

    useEffect(() => {
        if (!showManager) return;

        loadManagedRoutines();

    }, [showManager, loadManagedRoutines]);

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

    async function changeRoutineEnabled(id, enabled) {
        try {
            const response = await fetch(`/routines/${id}/enabled`, {
                method: 'PATCH',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify( {enabled}),
            });

            if(!response.ok) {
                throw new Error(`루틴 활성 상태 변경 실패 (${response.status})`);
            }

            await Promise.all([loadRoutines(), loadManagedRoutines()]);

        } catch (error) {
            console.log(error);
        }

    }

    async function deleteRoutine(id) {
        try {
            const response = await fetch(`/routines/${id}`, {
                method: 'DELETE'
            });

            if(!response.ok) {
                throw new Error(`루틴 삭제 실패 (${response.status})`);
            }

            await Promise.all([loadRoutines(), loadManagedRoutines()]);

        } catch (error) {
            console.log(error);
        }
    }

    async function addRoutine(event) {
        event.preventDefault();
        const title = routineTitle.trim();

        if(!title) {
            return;
        }
        try {
            const response = await fetch(`/routines`,{
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    title,
                    startDate:showPeriod && startDate ? startDate : null,
                    endDate:showPeriod && endDate ? endDate : null})
                }
            )
            if(!response.ok) {
                throw new Error(`루틴 등록 실패 (${response.status})`);
            }

            setRoutineTitle('');
            setStartDate('');
            setEndDate('');
            setShowPeriod(false);
            await Promise.all([loadRoutines(), loadManagedRoutines()]);

        } catch (error) {
            console.log(error);
        }
    }

    const completedCount = routines.filter((routine) => routine.completed).length;


    return (
        <section className="routine-panel">
            <h2>오늘의 루틴 · 완료 {completedCount}/{routines.length}</h2>
            <input
                type="button"
                value="루틴 추가·관리"
                onClick={() => setShowManager((current) => !current)}
            />

            {showManager && (
                <div>
                    <form onSubmit={addRoutine}>
                        <label>
                            루틴 제목
                            <input
                                type="text"
                                value={routineTitle}
                                onChange={(event) => setRoutineTitle(event.currentTarget.value)}
                                required
                            />
                        </label>
                        <input
                            type="button"
                            value="기간 설정"
                            onClick={() => setShowPeriod((current) => !current)}
                        />

                        {showPeriod && (
                            <div className="routine-period">
                                <label>
                                    시작일
                                    <input
                                        type="date"
                                        value={startDate}
                                        onChange={(event) => setStartDate(event.currentTarget.value)}
                                    />
                                </label>

                                <label>
                                    종료일
                                    <input
                                        type="date"
                                        value={endDate}
                                        onChange={(event) => setEndDate(event.currentTarget.value)}
                                    />
                                </label>
                            </div>
                        )}

                        <button type="submit">등록</button>
                    </form>

                    <h3>전체 루틴</h3>
                    <ul className="routine-manager-list">
                        {managedRoutines.map((routine) => (
                            <li key={routine.id}>
                                {routine.title} · {routine.enabled ? '활성' : '비활성'}

                                <button
                                    type="button"
                                    onClick={() => changeRoutineEnabled(routine.id, !routine.enabled)}
                                >
                                    {routine.enabled ? '끄기' : '켜기'}
                                </button>
                                <button type="button" onClick={() => deleteRoutine(routine.id)}>
                                    삭제
                                </button>
                            </li>
                    ))}
                    </ul>
                </div>

            )}
            {showManager && <h3>오늘의 체크리스트</h3>}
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