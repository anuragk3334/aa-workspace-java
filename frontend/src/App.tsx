import { useState } from 'react';
import { HomePage } from './pages/HomePage';
import { StudentsPage } from './pages/StudentsPage';
import { ClassSectionsPage } from './pages/ClassSectionsPage';
import { AttendancePage } from './pages/AttendancePage';

type View = 'home' | 'students' | 'sections' | 'attendance';

const App = () => {
  const [view, setView] = useState<View>('students');

  const renderView = () => {
    switch (view) {
      case 'home':
        return <HomePage />;
      case 'sections':
        return <ClassSectionsPage />;
      case 'attendance':
        return <AttendancePage />;
      default:
        return <StudentsPage />;
    }
  };

  return (
    <div className="app">
      <nav className="app-nav">
        <button type="button" onClick={() => setView('home')} aria-current={view === 'home'}>
          Home
        </button>
        <button
          type="button"
          onClick={() => setView('students')}
          aria-current={view === 'students'}
        >
          Students
        </button>
        <button
          type="button"
          onClick={() => setView('sections')}
          aria-current={view === 'sections'}
        >
          Class Sections
        </button>
        <button
          type="button"
          onClick={() => setView('attendance')}
          aria-current={view === 'attendance'}
        >
          Attendance
        </button>
      </nav>
      {renderView()}
    </div>
  );
};

export default App;
