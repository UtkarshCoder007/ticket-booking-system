import http from "k6/http";

export const options = {
    vus: 100,
    iterations: 100,
};

const token = "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiVVNFUiIsInVzZXJJZCI6MSwic3ViIjoiZmFuMTIzIiwiaWF0IjoxNzcwOTY4NTY3LCJleHAiOjE3NzEwMDQ1Njd9.kW98aiXdJTryAsDrtWIKXOePeH77m9j2e0vDVgFuYug";

export default function () {
    const payload = JSON.stringify({
        matchId: 2,
        userId: Math.floor(Math.random() * 100000),
        seatIds: [1183] // choose a real seatId
    });

    const params = {
        headers: {
            "Content-Type": "application/json",
            Authorization : `Bearer ${token}`,
        },
    };

    http.post(
        "http://localhost:8080/api/seats/hold",
        payload,
        params
    );
}
