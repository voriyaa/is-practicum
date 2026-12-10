from unittest.mock import MagicMock

import app


def test_health():
    response = app.app.test_client().get('/health')

    assert response.status_code == 200
    assert response.get_json() == {'status': 'ok'}


def test_visits(monkeypatch):
    connect = MagicMock()
    connection = connect.return_value.__enter__.return_value
    connection.execute.return_value.fetchone.return_value = (4,)
    monkeypatch.setattr(app, 'connect', connect)

    response = app.app.test_client().get('/')

    assert response.status_code == 200
    assert response.get_json() == {'visits': 4}
    connection.execute.assert_any_call('INSERT INTO visits DEFAULT VALUES')
