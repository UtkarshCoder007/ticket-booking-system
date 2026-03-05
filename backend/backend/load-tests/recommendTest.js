import http from "k6/http";
import { sleep } from "k6";

export const options = {
    vus: 500,
    iterations: 500,
};

const token = "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiVVNFUiIsInVzZXJJZCI6MSwic3ViIjoiZmFuMTIzIiwiaWF0IjoxNzcyNjk5NTk2LCJleHAiOjE3NzI3MzU1OTZ9.NF6k4-a0KcdKg_qepj9tGhwu_6XoJWBs16gtS2ptUfE";

const params = {
    headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
    },
};

export default function () {

    sleep(Math.random() * 0.05);

    const recommendPayload = JSON.stringify({
        matchId: 2,
        category: "ECONOMY",
        seatCount: 2
    });

    const res = http.post(
        "http://localhost:8080/api/seats/recommend",
        recommendPayload,
        params
    );

    if (res.status !== 200) {
        console.log(`VU ${__VU}: allocation failed`);
        return;
    }

    const body = JSON.parse(res.body);

    if (!body.seatIds || body.seatIds.length === 0) {
        console.log(`VU ${__VU}: no seats available`);
        return;
    }

    const seatIds = body.seatIds.map(s => s.seatId);

    console.log(`VU ${__VU} allocated seats: ${seatIds}`);
}
