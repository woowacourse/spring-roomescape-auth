# 방탈출 인증과 인가

## 1단계 - 웹에서 로그인하기

- [x] name, username, password를 입력받아 회원가입할 수 있다.
    - [x] username은 중복될 수 없다.
    - 중복시 409 Conflict 에러 응답을 반환한다.
      ```
      409 Conflict
      {
          "message": "이미 존재하는 username입니다. 다른 username을 선택해주세요."
      }
      ```
- [x] username과 password를 입력받아 로그인할 수 있다.
    - [x] 로그인에 실패하면 401 에러 응답을 반환한다.
      ```
      401 Unauthorized
      {
          "message": "로그인에 실패했습니다. 아이디와 비밀번호를 확인해주세요."
      }
      ```
- [x] 기존 예약 도메인에 user 도메인 연관관계를 적용한다.
- [x] 로그인한 사용자는 예약을 생성할 수 있다.
- [x] 로그인한 사용자는 자신의 예약을 조회할 수 있다.